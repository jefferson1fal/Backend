package com.kairos.postgresql.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI componentBOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Componente B - Proveedores y Facturas")
                        .version("1.0.0")
                        .description("API para gestión de proveedores y facturas sobre PostgreSQL.")
                        .contact(new Contact().name("Equipo Componente B").email("soporte+b@example.com"))
                        .license(new License().name("Apache-2.0").url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .addServersItem(new Server().url("http://localhost:8081").description("Entorno local de desarrollo"));
    }
}
