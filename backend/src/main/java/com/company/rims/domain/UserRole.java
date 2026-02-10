package com.company.rims.domain;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name="user_role")
@Getter @Setter @NoArgsConstructor
public class UserRole {
    @EmbeddedId
    private Id id = new Id();

    @Column(nullable=false)
    private OffsetDateTime createdAt;

    @Embeddable
    @Getter @Setter @NoArgsConstructor
    public static class Id implements Serializable {
        @Column(name="user_id") private UUID userId;
        @Column(name="role_id") private UUID roleId;
    }
}
