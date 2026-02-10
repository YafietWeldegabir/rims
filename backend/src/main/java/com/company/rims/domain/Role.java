package com.company.rims.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name="role",
        uniqueConstraints = @UniqueConstraint(name="uq_role_name_per_tenant", columnNames={"tenant_id","name"}))
@Getter @Setter @NoArgsConstructor
public class Role {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional=false)
    @JoinColumn(name="tenant_id")
    private Tenant tenant;

    @Column(nullable=false, length=80)
    private String name;

    @Column(nullable=false, length=20)
    private String scope = "STORE"; // TENANT or STORE

    @Column(nullable=false)
    private OffsetDateTime createdAt;
}
