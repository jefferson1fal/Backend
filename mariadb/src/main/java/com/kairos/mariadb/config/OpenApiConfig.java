package com.kairos.mariadb.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI componenteAOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Componente A - Clientes y Pedidos")
                        .version("1.0.0")
                        .description("API para gestión de clientes y pedidos sobre MariaDB.\n\nIncluye endpoints para crear y consultar clientes, y para registrar y listar pedidos.")
                        .license(new License().name("Apache-2.0").url("https://www.apache.org/licenses/LICENSE-2.0.html"))
                )
                .servers(List.of(new Server().url("http://localhost:8080").description("Entorno local de desarrollo")));
    }
}
