package com.scholarix.vectorsearch.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Scholarix Vector Search API")
                        .version("1.0.0")
                        .description("Semantic search API for matching scholarships with user profiles using vector embeddings")
                        .contact(new Contact()
                                .name("Scholarix Team")
                                .email("support@scholarix.com")));
    }
}
