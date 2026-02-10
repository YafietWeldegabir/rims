package com.company.rims.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name="app_user",
        uniqueConstraints = @UniqueConstraint(name="uq_user_email_per_tenant", columnNames={"tenant_id","email"}))
@Getter @Setter @NoArgsConstructor
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional=false)
    @JoinColumn(name="tenant_id")
    private Tenant tenant;

    @Column(nullable=false, length=254)
    private String email;

    @Column(nullable=false, length=255)
    private String passwordHash;

    @Column(length=200)
    private String fullName;

    @Column(nullable=false, length=30)
    private String status = "ACTIVE";

    private OffsetDateTime lastLoginAt;

    @Column(nullable=false)
    private OffsetDateTime createdAt;
}
