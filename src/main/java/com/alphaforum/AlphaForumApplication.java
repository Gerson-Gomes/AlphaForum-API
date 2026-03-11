package com.alphaforum;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "Alpha Forum API",
                version = "v1",
                description = "A RESTful CRUD API for a web forum supporting users, categories, threads, posts, and replies with role-based access control."
        )
)
public class AlphaForumApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlphaForumApplication.class, args);
    }
}
