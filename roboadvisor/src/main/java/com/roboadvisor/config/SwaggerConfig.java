// config/SwaggerConfig.java
package com.roboadvisor.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI roboAdvisorOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI Robo-Advisor API")
                        .description("AI-Powered Robo-Advisor with Behavioral Analysis")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Robo-Advisor Team")
                                .email("support@roboadvisor.com")));
    }
}