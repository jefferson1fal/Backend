package com.kairos.postgresql.service;

import com.kairos.postgresql.dev.model.Factura;
import com.kairos.postgresql.dev.model.FacturaInput;
import com.kairos.postgresql.dev.model.PedidoReferencia;
import com.kairos.componentc.UtilC;
import java.math.BigDecimal;
import com.kairos.postgresql.domain.entity.FacturaEntity;
import com.kairos.postgresql.domain.entity.PedidoReferenciaEmbeddable;
import com.kairos.postgresql.domain.entity.ProveedorEntity;
import com.kairos.postgresql.domain.repository.FacturaRepository;
import com.kairos.postgresql.domain.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FacturaService {

    private final FacturaRepository facturaRepository;
    private final ProveedorRepository proveedorRepository;

    public FacturaService(FacturaRepository facturaRepository, ProveedorRepository proveedorRepository) {
        this.facturaRepository = facturaRepository;
        this.proveedorRepository = proveedorRepository;
    }

    @Transactional
    public Optional<Factura> create(FacturaInput input) {
        Optional<ProveedorEntity> proveedorOpt = proveedorRepository.findById(input.getProveedorId());
        if (proveedorOpt.isEmpty()) {
            return Optional.empty();
        }
        ProveedorEntity proveedor = proveedorOpt.get();

        FacturaEntity entity = new FacturaEntity();
        entity.setProveedor(proveedor);
        entity.setPedidos(input.getPedidos().stream().map(pr -> {
            PedidoReferenciaEmbeddable emb = new PedidoReferenciaEmbeddable();
            emb.setPedidoId(pr.getPedidoId());
            emb.setTotal(pr.getTotal());
            return emb;
        }).collect(Collectors.toList()));

    // total calculado con UtilC más arriba
    var totalBD = UtilC.calcularTotal(
        input.getPedidos().stream()
            .map(pr -> new com.kairos.componentc.model.Producto("PED-"+pr.getPedidoId(),
                pr.getTotal() == null ? BigDecimal.ZERO : BigDecimal.valueOf(pr.getTotal()), 1))
            .toList()
    );
    entity.setTotalFactura(totalBD.doubleValue());

        FacturaEntity saved = facturaRepository.save(entity);
        return Optional.of(toModel(saved));
    }

    @Transactional(readOnly = true)
    public Optional<Factura> getById(Long id) {
        return facturaRepository.findById(id).map(this::toModel);
    }

    @Transactional(readOnly = true)
    public List<Factura> listAll() {
        return facturaRepository.findAll().stream().map(this::toModel).collect(Collectors.toList());
    }

    private Factura toModel(FacturaEntity entity) {
        Factura model = new Factura();
        model.setId(entity.getId());
        model.setProveedorId(entity.getProveedor().getId());
        model.setTotalFactura(entity.getTotalFactura());
        model.setPedidos(entity.getPedidos().stream().map(emb -> {
            PedidoReferencia pr = new PedidoReferencia();
            pr.setPedidoId(emb.getPedidoId());
            pr.setTotal(emb.getTotal());
            return pr;
        }).collect(Collectors.toList()));
        return model;
    }
}
