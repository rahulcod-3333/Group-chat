package com.example.group_chat.friend.repo;

import com.example.group_chat.friend.graph.UserGraphNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserGraphRepo
        extends Neo4jRepository<UserGraphNode, Long> {

    // Find all users connected to this user through FRIEND relationships.
    @Query("""
        MATCH (user:User {userId: $userId})
              -[:FRIEND]-
              (friend:User)
        RETURN friend
        """)
    List<UserGraphNode> findFriends(
            @Param("userId") Long userId
    );


    // Check whether two users are already friends.
    @Query("""
        OPTIONAL MATCH (user1:User {userId: $userId1})
        OPTIONAL MATCH (user2:User {userId: $userId2})
        OPTIONAL MATCH (user1)-[friendship:FRIEND]-(user2)
        RETURN count(friendship) > 0 AS result
        """)
    boolean areFriends(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2
    );


    // Create a friendship between two existing graph nodes.
    // Returns true if both nodes were found and the query succeeded.
    @Query("""
        MATCH (user1:User {userId: $userId1})
        MATCH (user2:User {userId: $userId2})
        MERGE (user1)-[:FRIEND]-(user2)
        RETURN true AS created
        """)
    Boolean createFriendship(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2
    );


    // Remove the friendship between two users.
    @Query("""
        MATCH (user1:User {userId: $userId1})
              -[friendship:FRIEND]-
              (user2:User {userId: $userId2})
        DELETE friendship
        """)
    void removeFriendship(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2
    );
}