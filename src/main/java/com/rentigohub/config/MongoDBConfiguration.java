package com.rentigohub.config;

import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackages = "com.rentigohub")
public class MongoDBConfiguration {


    @Bean
    @ConfigurationProperties(prefix = "spring.data.mongodb")
    public MongoClientSettings mongoClientSettings() {
        return MongoClientSettings.builder().build();
    }

    @Bean
    public MongoClient mongoClient() {
        return MongoClients.create("mongodb+srv://root:root@sachin.vlhvp4u.mongodb.net/?retryWrites=true&w=majority&appName=sachin"); // Adjust URI
    }

    @Bean(name = "mongoTemplate")
    public MongoTemplate mongoTemplate() {
        return new MongoTemplate(mongoClient(), "pro11_test");
    }
}
