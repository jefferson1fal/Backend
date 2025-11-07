package com.kairos.mariadb;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
		info = @Info(
				title = "API Componente A - Clientes y Pedidos",
				version = "1.0.0",
				description = "API para gestión de clientes y pedidos sobre MariaDB.\n\nIncluye endpoints para crear y consultar clientes, y para registrar y listar pedidos."
		),
		servers = {
				@Server(url = "http://localhost:8080", description = "Entorno local de desarrollo")
		}
)
@SpringBootApplication
public class MariadbApplication {

	public static void main(String[] args) {
		SpringApplication.run(MariadbApplication.class, args);
	}

}
