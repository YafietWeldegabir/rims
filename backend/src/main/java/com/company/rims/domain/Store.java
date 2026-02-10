package com.company.rims.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name="store",
        uniqueConstraints = @UniqueConstraint(name="uq_store_code_per_tenant", columnNames={"tenant_id","code"}))
@Getter @Setter @NoArgsConstructor
public class Store {
    @Id @GeneratedValue
    private UUID id;

    @ManyToOne(optional=false)
    @JoinColumn(name="tenant_id")
    private Tenant tenant;

    @Column(nullable=false, length=50)
    private String code;

    @Column(nullable=false, length=200)
    private String name;

    @Column(columnDefinition="text")
    private String address;

    @Column(length=50)
    private String phone;

    @Column(length=64)
    private String timezone;

    @Column(nullable=false, length=30)
    private String status = "ACTIVE";

    @Column(nullable=false)
    private OffsetDateTime createdAt;
}
