package com.kairos.mariadb.service;

import com.kairos.mariadb.dev.model.Cliente;
import com.kairos.mariadb.dev.model.ClienteInput;
import com.kairos.mariadb.domain.entity.ClienteEntity;
import com.kairos.mariadb.domain.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ClienteService {
    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public Cliente create(ClienteInput input) {
        ClienteEntity entity = new ClienteEntity();
        entity.setNombre(input.getNombre());
        entity.setCorreo(input.getCorreo());
        entity = clienteRepository.save(entity);
        return toModel(entity);
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> getById(Long id) {
        return clienteRepository.findById(id).map(this::toModel);
    }

    @Transactional(readOnly = true)
    public List<Cliente> listAll() {
        return clienteRepository.findAll().stream().map(this::toModel).collect(Collectors.toList());
    }

    private Cliente toModel(ClienteEntity entity) {
        Cliente c = new Cliente();
        c.setId(entity.getId());
        c.setNombre(entity.getNombre());
        c.setCorreo(entity.getCorreo());
        return c;
    }
}
