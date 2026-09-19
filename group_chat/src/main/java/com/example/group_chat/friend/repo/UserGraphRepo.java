package com.example.group_chat.friend.repo;

import com.example.group_chat.friend.graph.UserGraphNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserGraphRepo extends Neo4jRepository<UserGraphNode , Long> {
    @Query("""
        MATCH (user:User {userId: $userId})
        -[:FRIEND]-
        (friend:User)
        RETURN friend
        """)
    List<UserGraphNode> findFriends(
            @Param("userId") Long userId
    );

    @Query("""
        MATCH (user1:User {userId: $userId1}),
              (user2:User {userId: $userId2})
        MERGE (user1)-[:FRIEND]-(user2)
        """)
    void createFriendship(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2
    );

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

    @Query("""
        MATCH (user1:User {userId: $userId1})
              -[:FRIEND]-
              (user2:User {userId: $userId2})
        RETURN count(user2) > 0
        """)
    boolean areFriends(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2
    );
}
