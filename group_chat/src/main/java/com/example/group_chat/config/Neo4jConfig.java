package com.example.group_chat.config;

import org.neo4j.driver.Driver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.neo4j.core.DatabaseSelectionProvider;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.data.neo4j.core.Neo4jTemplate;
import org.springframework.data.neo4j.core.mapping.Neo4jMappingContext;
import org.springframework.data.neo4j.core.transaction.Neo4jTransactionManager;

@Configuration
public class Neo4jConfig {

    @Bean("neo4jTemplate")
    public Neo4jTemplate neo4jTemplate(Neo4jClient neo4jClient, Neo4jMappingContext mappingContext,
            Driver driver, DatabaseSelectionProvider databaseSelectionProvider) {
        Neo4jTransactionManager neo4jTxManager =
                new Neo4jTransactionManager(driver, databaseSelectionProvider);

        return new Neo4jTemplate(neo4jClient, mappingContext, neo4jTxManager);
    }
}