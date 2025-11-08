package com.kairos.postgresql.service;

import com.kairos.postgresql.dev.model.Factura;
import com.kairos.postgresql.dev.model.FacturaInput;
import com.kairos.postgresql.dev.model.PedidoReferencia;
import com.kairos.postgresql.domain.entity.FacturaEntity;
import com.kairos.postgresql.domain.entity.PedidoReferenciaEmbeddable;
import com.kairos.postgresql.domain.entity.ProveedorEntity;
import com.kairos.postgresql.domain.repository.FacturaRepository;
import com.kairos.postgresql.domain.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import com.kairos.componentc.UtilC;

@Service
public class FacturaService {

    private final FacturaRepository facturaRepository;
    private final ProveedorRepository proveedorRepository;
    private static final Logger log = LoggerFactory.getLogger(FacturaService.class);

    public FacturaService(FacturaRepository facturaRepository, ProveedorRepository proveedorRepository) {
        this.facturaRepository = facturaRepository;
        this.proveedorRepository = proveedorRepository;
    }

    @Transactional
    public Optional<Factura> create(FacturaInput input) {
        try {
        Optional<ProveedorEntity> proveedorOpt = proveedorRepository.findById(input.getProveedorId());
        if (proveedorOpt.isEmpty()) {
            log.warn("Proveedor {} no encontrado al crear factura", input.getProveedorId());
            return Optional.empty();
        }
        ProveedorEntity proveedor = proveedorOpt.get();

        if (input.getPedidos() == null || input.getPedidos().isEmpty()) {
            log.warn("Intento de crear factura sin pedidos asociado a proveedor {}", proveedor.getId());
            return Optional.empty();
        }

        FacturaEntity entity = new FacturaEntity();
        entity.setProveedor(proveedor);
        // Recalcular totales reales consultando servicio A (MariaDB) y reemplazar totals por los verificados
        RestTemplate rest = new RestTemplate();
        BigDecimal totalFacturaBD = BigDecimal.ZERO;
        List<PedidoReferenciaEmbeddable> pedidosEmb = new java.util.ArrayList<>();
        for (var pr : input.getPedidos()) {
            PedidoReferenciaEmbeddable emb = new PedidoReferenciaEmbeddable();
            emb.setPedidoId(pr.getPedidoId());
            try {
                PedidoServicioA pedidoReal = rest.getForObject("http://localhost:8080/pedidos/" + pr.getPedidoId(), PedidoServicioA.class);
                BigDecimal totalPedidoBD = BigDecimal.ZERO;
                if (pedidoReal != null && pedidoReal.getProductos() != null) {
                    var productosC = pedidoReal.getProductos().stream().map(prod ->
                        new com.kairos.componentc.model.Producto(
                            null,
                            prod.getPrecio() == null ? BigDecimal.ZERO : BigDecimal.valueOf(prod.getPrecio()),
                            prod.getCantidad() == null ? 1 : prod.getCantidad()
                        )
                    ).toList();
                    totalPedidoBD = UtilC.calcularTotal(productosC);
                }
                BigDecimal pedidoRounded = totalPedidoBD.setScale(2, RoundingMode.HALF_UP);
                emb.setTotal(pedidoRounded.doubleValue());
                totalFacturaBD = totalFacturaBD.add(pedidoRounded);
            } catch (RestClientException ex) {
                emb.setTotal(0.0);
            }
            pedidosEmb.add(emb);
        }
        entity.setPedidos(pedidosEmb);
    entity.setTotalFactura(totalFacturaBD.setScale(2, RoundingMode.HALF_UP).doubleValue());

        FacturaEntity saved = facturaRepository.save(entity);
        return Optional.of(toModel(saved));
        } catch (Exception ex) {
            log.error("Error interno creando factura", ex);
            return Optional.empty();
        }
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
    // Redondear al exponer también
    model.setTotalFactura(entity.getTotalFactura() == null ? null : BigDecimal.valueOf(entity.getTotalFactura()).setScale(2, RoundingMode.HALF_UP).doubleValue());
        model.setPedidos(entity.getPedidos().stream().map(emb -> {
            PedidoReferencia pr = new PedidoReferencia();
            pr.setPedidoId(emb.getPedidoId());
            pr.setTotal(emb.getTotal());
            return pr;
        }).collect(Collectors.toList()));
        return model;
    }

    // Clases internas para mapear respuesta del servicio A
    @SuppressWarnings("unused")
    private static class PedidoServicioA {
        private List<ProductoPedido> productos;
        public List<ProductoPedido> getProductos() { return productos; }
        public void setProductos(List<ProductoPedido> productos) { this.productos = productos; }
    }
    @SuppressWarnings("unused")
    private static class ProductoPedido {
        private Double precio; private Integer cantidad;
        public Double getPrecio() { return precio; }
        public void setPrecio(Double precio) { this.precio = precio; }
        public Integer getCantidad() { return cantidad; }
        public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    }
}
