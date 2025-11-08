package com.kairos.mariadb.web;

import com.kairos.mariadb.dev.model.Cliente;
import com.kairos.mariadb.dev.model.ClienteInput;
import com.kairos.mariadb.dev.spec.ClientesApi;
import com.kairos.mariadb.service.ClienteService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.kairos.componentc.UtilC;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/clientes")
public class ClientesController implements ClientesApi {

    private final ClienteService clienteService;

    public ClientesController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // POST /clientes - crear cliente
    @Override
    @PostMapping
    public ResponseEntity<Cliente> createCliente(@RequestBody ClienteInput clienteInput) {
        if (clienteInput == null || clienteInput.getNombre() == null || clienteInput.getCorreo() == null) {
            return ResponseEntity.badRequest().build();
        }
        Cliente created = clienteService.create(clienteInput);
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create("/clientes/" + created.getId()));
        // Generar un código único con Component C y devolverlo como header informativo
        headers.add("X-Codigo-Unico", UtilC.generarCodigoUnico("CLI"));
        return new ResponseEntity<>(created, headers, HttpStatus.CREATED);
    }

    // GET /clientes/{id} - obtener cliente por id
    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Cliente> getClienteById(@PathVariable Long id) {
        Optional<Cliente> c = clienteService.getById(id);
        return c.map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // GET /clientes - listar todos los clientes
    @Override
    @GetMapping
    public ResponseEntity<List<Cliente>> listClientes() {
        return ResponseEntity.ok(clienteService.listAll());
    }
}
