package com.kairos.postgresql.web;

import com.kairos.postgresql.dev.model.Factura;
import com.kairos.postgresql.dev.model.FacturaInput;
import com.kairos.postgresql.dev.spec.FacturasApi;
import com.kairos.postgresql.service.FacturaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
public class FacturasController implements FacturasApi {

    private final FacturaService facturaService;

    public FacturasController(FacturaService facturaService) {
        this.facturaService = facturaService;
    }

    @Override
    public ResponseEntity<Factura> createFactura(FacturaInput facturaInput) {
        if (facturaInput == null || facturaInput.getProveedorId() == null || facturaInput.getPedidos() == null) {
            return ResponseEntity.badRequest().build();
        }
        Optional<Factura> created = facturaService.create(facturaInput);
        return created
                .map(f -> ResponseEntity.created(URI.create("/facturas/" + f.getId())).body(f))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<List<Factura>> listFacturas() {
        return ResponseEntity.ok(facturaService.listAll());
    }

    @Override
    public ResponseEntity<Factura> getFacturaById(Long id) {
        return facturaService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
