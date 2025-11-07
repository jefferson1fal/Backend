package com.kairos.mariadb.web;

import com.kairos.componentc.UtilC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BridgeController {

    @GetMapping("/bridge/proveedores")
    public ResponseEntity<String> proxyListProveedores() {
        // Invoca al Componente B (PostgreSQL) para cerrar el flujo circular desde C
        String url = "http://localhost:8081/proveedores";
        String body = UtilC.invocarEndpointGet(url);
        return ResponseEntity.ok(body);
    }
}
