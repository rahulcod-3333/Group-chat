package com.example.group_chat.friend.graph;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

@Node("User")
@Getter
@Setter
@NoArgsConstructor
public class UserGraphNode {
    @Id
    private Long userId;

    @Property("name")
    private String name;
}
