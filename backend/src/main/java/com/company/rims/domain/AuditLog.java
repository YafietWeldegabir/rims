package com.company.rims.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name="audit_log")
@Getter @Setter @NoArgsConstructor
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.UUID)

    private UUID id;

    @ManyToOne(optional=false)
    @JoinColumn(name="tenant_id")
    private Tenant tenant;

    @ManyToOne
    @JoinColumn(name="store_id")
    private Store store;

    @ManyToOne
    @JoinColumn(name="user_id")
    private AppUser user;

    @Column(nullable=false, length=80)
    private String action;

    @Column(length=80)
    private String entityType;

    private UUID entityId;

    @Column(columnDefinition="jsonb")
    private String metadataJson;

    @Column(nullable=false)
    private OffsetDateTime createdAt;
}
