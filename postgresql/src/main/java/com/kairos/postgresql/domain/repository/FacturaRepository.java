package com.kairos.postgresql.domain.repository;

import com.kairos.postgresql.domain.entity.FacturaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacturaRepository extends JpaRepository<FacturaEntity, Long> {
}
