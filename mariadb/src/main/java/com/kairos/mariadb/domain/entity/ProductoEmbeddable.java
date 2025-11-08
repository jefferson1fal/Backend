package com.kairos.mariadb.domain.entity;

import jakarta.persistence.Embeddable;

@Embeddable
public class ProductoEmbeddable {
    private String nombre;
    private Double precio;
    // Nueva columna para cantidad explícita del producto en el pedido
    private Integer cantidad;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
