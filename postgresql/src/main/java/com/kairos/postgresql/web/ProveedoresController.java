package com.kairos.postgresql.web;

import com.kairos.postgresql.dev.model.Proveedor;
import com.kairos.postgresql.dev.model.ProveedorInput;
import com.kairos.postgresql.dev.spec.ProveedoresApi;
import com.kairos.postgresql.service.ProveedorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import com.kairos.componentc.UtilC;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
public class ProveedoresController implements ProveedoresApi {

    private final ProveedorService proveedorService;

    public ProveedoresController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @Override
    public ResponseEntity<Proveedor> createProveedor(ProveedorInput proveedorInput) {
        if (proveedorInput == null || proveedorInput.getNombre() == null || proveedorInput.getCorreo() == null) {
            return ResponseEntity.badRequest().build();
        }
        Proveedor created = proveedorService.create(proveedorInput);
        URI location = URI.create("/proveedores/" + created.getId());
        // Añadir código único en header usando Component C
        return ResponseEntity.created(location)
                .header("X-Codigo-Unico", UtilC.generarCodigoUnico("PROV"))
                .body(created);
    }

    @Override
    public ResponseEntity<List<Proveedor>> listProveedores() {
        return ResponseEntity.ok(proveedorService.listAll());
    }

    // GET /proveedores/{id}
    @GetMapping("/proveedores/{id}")
    public ResponseEntity<Proveedor> getProveedorById(@PathVariable Long id) {
        Optional<Proveedor> prov = proveedorService.getById(id);
        return prov.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
