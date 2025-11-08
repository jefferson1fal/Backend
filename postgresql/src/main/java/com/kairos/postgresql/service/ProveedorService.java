package com.kairos.postgresql.service;

import com.kairos.postgresql.dev.model.Proveedor;
import com.kairos.postgresql.dev.model.ProveedorInput;
import com.kairos.postgresql.domain.entity.ProveedorEntity;
import com.kairos.postgresql.domain.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    public ProveedorService(ProveedorRepository proveedorRepository) {
        this.proveedorRepository = proveedorRepository;
    }

    @Transactional
    public Proveedor create(ProveedorInput input) {
        ProveedorEntity entity = new ProveedorEntity();
        entity.setNombre(input.getNombre());
        entity.setCorreo(input.getCorreo());
        ProveedorEntity saved = proveedorRepository.save(entity);
        return toModel(saved);
    }

    @Transactional(readOnly = true)
    public List<Proveedor> listAll() {
        return proveedorRepository.findAll().stream()
                .map(this::toModel)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<Proveedor> getById(Long id) {
        return proveedorRepository.findById(id).map(this::toModel);
    }

    private Proveedor toModel(ProveedorEntity entity) {
        Proveedor model = new Proveedor();
        model.setId(entity.getId());
        model.setNombre(entity.getNombre());
        model.setCorreo(entity.getCorreo());
        return model;
    }
}
