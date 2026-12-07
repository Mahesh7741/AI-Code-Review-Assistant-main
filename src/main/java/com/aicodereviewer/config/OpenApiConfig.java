package com.aicodereviewer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI Code Review Assistant API")
                        .description("Enterprise-grade AI-powered code review system. " +
                                "Analyzes GitHub Pull Requests for code smells, security vulnerabilities, " +
                                "optimization opportunities, and architecture concerns using OpenAI GPT-4.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("AI Code Review Team")
                                .email("dev@aicodereviewer.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080/api").description("Local Development"),
                        new Server().url("https://api.aicodereviewer.com/api").description("Production")
                ));
    }
}
