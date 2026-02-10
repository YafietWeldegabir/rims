package com.company.rims.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="permission")
@Getter @Setter @NoArgsConstructor
public class Permission {
    @Id
    @Column(length=120)
    private String code;

    @Column(length=255)
    private String description;
}
