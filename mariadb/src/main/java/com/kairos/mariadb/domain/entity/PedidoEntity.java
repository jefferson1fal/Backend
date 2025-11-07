package com.kairos.mariadb.domain.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class PedidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private ClienteEntity cliente;

    @ElementCollection
    @CollectionTable(name = "pedido_productos", joinColumns = @JoinColumn(name = "pedido_id"))
    private List<ProductoEmbeddable> productos = new ArrayList<>();

    @Column(nullable = false)
    private Double total;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ClienteEntity getCliente() { return cliente; }
    public void setCliente(ClienteEntity cliente) { this.cliente = cliente; }

    public List<ProductoEmbeddable> getProductos() { return productos; }
    public void setProductos(List<ProductoEmbeddable> productos) { this.productos = productos; }

    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
}
