package com.kairos.postgresql.web;

import com.kairos.componentc.UtilC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BridgeController {

    @GetMapping("/bridge/clientes")
    public ResponseEntity<String> proxyListClientes() {
        // Invoca al Componente A (MariaDB)
        String url = "http://localhost:8080/clientes";
        String body = UtilC.invocarEndpointGet(url);
        return ResponseEntity.ok(body);
    }
}
