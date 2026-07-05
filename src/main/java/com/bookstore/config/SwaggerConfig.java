package com.bookstore.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI bookstoreOpenAPI() {
        Server localServer = new Server();
        localServer.setUrl("/api");
        localServer.setDescription("Default Local Server Context Path");

        Contact contact = new Contact();
        contact.setEmail("support@bookstore.com");
        contact.setName("Bookstore Support Team");
        contact.setUrl("https://www.bookstore.com");

        License mitLicense = new License()
                .name("MIT License")
                .url("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title("Online Book Store Backend RESTful APIs")
                .version("1.0.0")
                .contact(contact)
                .description("Production-ready, highly normalized clean architecture REST APIs for an Online Bookstore. " +
                        "Note: Authenticate operations by supplying X-User-Id and X-User-Role (ADMIN / CUSTOMER) in request headers.")
                .license(mitLicense);

        return new OpenAPI()
                .info(info)
                .servers(List.of(localServer));
    }
}
