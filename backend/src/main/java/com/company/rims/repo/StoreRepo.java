package com.company.rims.repo;

import com.company.rims.domain.Store;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StoreRepo extends JpaRepository<Store, UUID> {
    Optional<Store> findByIdAndTenant_Id(UUID id, UUID tenantId);
}
