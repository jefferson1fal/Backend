package com.kairos.mariadb.domain.repository;

import com.kairos.mariadb.domain.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {
    Optional<ClienteEntity> findByCorreo(String correo);
}
