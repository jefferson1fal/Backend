package com.kairos.postgresql.web;

import com.kairos.postgresql.dev.model.Factura;
import com.kairos.postgresql.dev.model.FacturaInput;
import com.kairos.postgresql.service.FacturaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/facturas")
public class FacturasController {

    private final FacturaService facturaService;

    public FacturasController(FacturaService facturaService) {
        this.facturaService = facturaService;
    }

    // POST /facturas - crear factura
    @PostMapping
    public ResponseEntity<Factura> createFactura(@RequestBody FacturaInput facturaInput) {
        if (facturaInput == null || facturaInput.getProveedorId() == null || facturaInput.getPedidos() == null) {
            return ResponseEntity.badRequest().build();
        }
        Optional<Factura> created = facturaService.create(facturaInput);
        return created
                .map(f -> ResponseEntity.created(URI.create("/facturas/" + f.getId())).body(f))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // GET /facturas - listar facturas
    @GetMapping
    public ResponseEntity<List<Factura>> listFacturas() {
        return ResponseEntity.ok(facturaService.listAll());
    }

    // GET /facturas/{id} - obtener factura por id
    @GetMapping("/{id}")
    public ResponseEntity<Factura> getFacturaById(@PathVariable Long id) {
        return facturaService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
