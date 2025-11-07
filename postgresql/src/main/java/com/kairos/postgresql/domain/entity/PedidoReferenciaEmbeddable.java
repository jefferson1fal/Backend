package com.kairos.postgresql.domain.entity;

import jakarta.persistence.Embeddable;

@Embeddable
public class PedidoReferenciaEmbeddable {
    private Long pedidoId;
    private Double total;

    public Long getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(Long pedidoId) {
        this.pedidoId = pedidoId;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }
}
