package com.kairos.postgresql.domain.repository;

import com.kairos.postgresql.domain.entity.ProveedorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProveedorRepository extends JpaRepository<ProveedorEntity, Long> {
}
