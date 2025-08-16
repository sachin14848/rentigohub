package com.rentigohub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Rentigo Hub")
                        .version("v1")
                        .description("RentigoHub: Peer-to-peer app to rent anything or offer items for rent—tools, electronics, vehicles, and more. Easy, secure, and flexible rentals.")
                        .contact(new Contact()
                                .name("Sachin")
                                .email("you@example.com")));
    }
}
