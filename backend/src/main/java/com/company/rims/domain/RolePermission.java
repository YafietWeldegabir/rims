package com.company.rims.domain;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.util.UUID;

@Entity @Table(name="role_permission")
@Getter @Setter @NoArgsConstructor
public class RolePermission {
    @EmbeddedId
    private Id id = new Id();

    @Embeddable
    @Getter @Setter @NoArgsConstructor
    public static class Id implements Serializable {
        @Column(name="role_id") private UUID roleId;
        @Column(name="permission_code") private String permissionCode;
    }
}
