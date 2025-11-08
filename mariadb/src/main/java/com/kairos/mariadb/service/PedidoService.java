package com.kairos.mariadb.service;

import com.kairos.mariadb.dev.model.Pedido;
import com.kairos.mariadb.dev.model.PedidoInput;
import com.kairos.mariadb.dev.model.Producto;
import com.kairos.componentc.UtilC;
import com.kairos.mariadb.domain.entity.ClienteEntity;
import com.kairos.mariadb.domain.entity.PedidoEntity;
import com.kairos.mariadb.domain.entity.ProductoEmbeddable;
import com.kairos.mariadb.domain.repository.ClienteRepository;
import com.kairos.mariadb.domain.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PedidoService {
    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;

    public PedidoService(PedidoRepository pedidoRepository, ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public Pedido create(PedidoInput input) {
        ClienteEntity cliente = clienteRepository.findById(input.getClienteId())
                .orElseThrow(() -> new NoSuchElementException("Cliente no encontrado"));

        PedidoEntity entity = new PedidoEntity();
        entity.setCliente(cliente);

        List<ProductoEmbeddable> items = input.getProductos().stream().map(this::toEmbeddable).collect(Collectors.toList());
        entity.setProductos(items);
        // Calcular total usando Component C con cantidad explícita
        var productosC = input.getProductos().stream().map(prod ->
            new com.kairos.componentc.model.Producto(
                prod.getNombre(),
                prod.getPrecio() == null ? java.math.BigDecimal.ZERO : java.math.BigDecimal.valueOf(prod.getPrecio()),
                prod.getCantidad() == null ? 1 : prod.getCantidad()
            )
        ).toList();
    var totalBD = UtilC.calcularTotal(productosC);
    // redondeo a 2 decimales
    java.math.BigDecimal totalRounded = totalBD.setScale(2, java.math.RoundingMode.HALF_UP);
    entity.setTotal(totalRounded.doubleValue());

        entity = pedidoRepository.save(entity);
        return toModel(entity);
    }

    @Transactional(readOnly = true)
    public Optional<Pedido> getById(Long id) {
        return pedidoRepository.findById(id).map(this::toModel);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listAll() {
        return pedidoRepository.findAll().stream().map(this::toModel).collect(Collectors.toList());
    }

    private ProductoEmbeddable toEmbeddable(Producto p) {
        ProductoEmbeddable e = new ProductoEmbeddable();
        e.setNombre(p.getNombre());
        e.setPrecio(p.getPrecio());
        e.setCantidad(p.getCantidad() == null ? 1 : p.getCantidad());
        return e;
    }

    private Pedido toModel(PedidoEntity entity) {
    Pedido p = new Pedido();
    p.setId(entity.getId());
    p.setClienteId(entity.getCliente().getId());
        List<Producto> productos = entity.getProductos().stream().map(pe -> {
            Producto producto = new Producto();
            producto.setNombre(pe.getNombre());
            producto.setPrecio(pe.getPrecio());
            producto.setCantidad(pe.getCantidad());
            return producto;
        }).collect(Collectors.toList());
        p.setProductos(productos);
        // Recalcular total desde productos para consistencia y redondear
        var productosC = productos.stream().map(prod ->
            new com.kairos.componentc.model.Producto(
                prod.getNombre(),
                prod.getPrecio() == null ? java.math.BigDecimal.ZERO : java.math.BigDecimal.valueOf(prod.getPrecio()),
                prod.getCantidad() == null ? 1 : prod.getCantidad()
            )
        ).toList();
        java.math.BigDecimal totalBD = UtilC.calcularTotal(productosC).setScale(2, java.math.RoundingMode.HALF_UP);
        p.setTotal(totalBD.doubleValue());
        return p;
    }
}
