package com.company.rims.repo;

import com.company.rims.domain.UserStore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserStoreRepo extends JpaRepository<UserStore, UserStore.Id> {
    boolean existsById_UserIdAndId_StoreId(UUID userId, UUID storeId);
}
