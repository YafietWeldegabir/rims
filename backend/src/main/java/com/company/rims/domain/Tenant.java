package com.company.rims.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "tenant")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Tenant {
    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 10)
    private String currency;

    @Column(nullable = false, length = 64)
    private String timezone;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name="created_at", nullable = false)
    private OffsetDateTime createdAt;
}
