package com.kairos.mariadb.web;

import com.kairos.mariadb.dev.model.Pedido;
import com.kairos.mariadb.dev.model.PedidoInput;
import com.kairos.mariadb.dev.spec.PedidosApi;
import com.kairos.mariadb.service.PedidoService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@RestController
@RequestMapping("/pedidos")
public class PedidosController implements PedidosApi {

    private final PedidoService pedidoService;

    public PedidosController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // POST /pedidos - crear pedido
    @Override
    @PostMapping
    public ResponseEntity<Pedido> createPedido(@RequestBody PedidoInput pedidoInput) {
        if (pedidoInput == null || pedidoInput.getClienteId() == null || pedidoInput.getProductos() == null) {
            return ResponseEntity.badRequest().build();
        }
        try {
            Pedido created = pedidoService.create(pedidoInput);
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(URI.create("/pedidos/" + created.getId()));
            return new ResponseEntity<>(created, headers, HttpStatus.CREATED);
        } catch (NoSuchElementException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // GET /pedidos/{id} - obtener pedido por id
    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> getPedidoById(@PathVariable Long id) {
        Optional<Pedido> p = pedidoService.getById(id);
        return p.map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // GET /pedidos - listar pedidos
    @Override
    @GetMapping
    public ResponseEntity<List<Pedido>> listPedidos() {
        return ResponseEntity.ok(pedidoService.listAll());
    }
}
