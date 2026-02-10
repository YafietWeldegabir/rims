package com.company.rims.repo;

import com.company.rims.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditLogRepo extends JpaRepository<AuditLog, UUID> {}
