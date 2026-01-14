package com.kalas.interview.printapp.repository;

import com.kalas.interview.printapp.domain.PrinterEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PrinterRepository extends JpaRepository<PrinterEntity, Long> {

    Optional<PrinterEntity> findByTenantIdAndId(UUID tenantId, Long id);
}
