package com.kalas.interview.printapp.repository;

import com.kalas.interview.printapp.domain.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TenantRepository extends JpaRepository<TenantEntity, UUID> {
    // findById provided by JpaRepository
}
