package com.kalas.interview.printapp.repository;

import com.kalas.interview.printapp.domain.JobStatus;
import com.kalas.interview.printapp.domain.PrintJobEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PrintJobRepository extends JpaRepository<PrintJobEntity, Long> {

    Optional<PrintJobEntity> findByTenantIdAndId(UUID tenantId, Long id);

    @Query("SELECT j FROM PrintJobEntity j WHERE j.tenantId = :tenantId " +
           "AND (:status IS NULL OR j.status = :status) " +
           "AND (:userId IS NULL OR j.userId = :userId) " +
           "AND (:printerId IS NULL OR j.printerId = :printerId)")
    Page<PrintJobEntity> findByTenantIdWithFilters(
            @Param("tenantId") UUID tenantId,
            @Param("status") JobStatus status,
            @Param("userId") Long userId,
            @Param("printerId") Long printerId,
            Pageable pageable
    );
}
