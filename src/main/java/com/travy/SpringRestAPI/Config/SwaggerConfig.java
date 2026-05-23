package com.travy.SpringRestAPI.Config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Koins Fintech API",
        version = "v1.0.0",
        contact = @Contact(
            name = "Koins Dev Team", 
            email = "support@koins.com",
            url = "http://koins.com"
        ),
        license = @License(
            name = "Apache 2.0", 
            url = "https://www.apache.org/licenses/LICENSE-2.0"
        ),
        termsOfService = "https://koins.com/terms",
        description = "REST API for Koins Fintech Loan & Wallet Management System"
    ),
    servers = {
        @Server(url = "http://localhost:8080", description = "Local development server"),
        @Server(url = "https://api.koins.com", description = "Production server")
    }
)
@SecurityScheme(
    name = "Koins-Fintech-API",   
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class SwaggerConfig {
   
}
