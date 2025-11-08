package com.kairos.postgresql.domain.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "facturas")
public class FacturaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id", nullable = false)
    private ProveedorEntity proveedor;

    @ElementCollection
    @CollectionTable(name = "factura_pedidos", joinColumns = @JoinColumn(name = "factura_id"))
    private List<PedidoReferenciaEmbeddable> pedidos = new ArrayList<>();

    @Column(name = "total_factura")
    private Double totalFactura;

    // Indica si la factura está pendiente de pago (por pagar) o ya fue pagada
    // Se deja nullable=true para evitar fallo al agregar la columna en esquemas existentes
    @Column(name = "por_pagar")

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ProveedorEntity getProveedor() {
        return proveedor;
    }

    public void setProveedor(ProveedorEntity proveedor) {
        this.proveedor = proveedor;
    }

    public List<PedidoReferenciaEmbeddable> getPedidos() {
        return pedidos;
    }

    public void setPedidos(List<PedidoReferenciaEmbeddable> pedidos) {
        this.pedidos = pedidos;
    }

    public Double getTotalFactura() {
        return totalFactura;
    }

    public void setTotalFactura(Double totalFactura) {
        this.totalFactura = totalFactura;
    }

}
