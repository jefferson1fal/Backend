package com.kairos.mariadb.domain.repository;

import com.kairos.mariadb.domain.entity.PedidoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<PedidoEntity, Long> { }
