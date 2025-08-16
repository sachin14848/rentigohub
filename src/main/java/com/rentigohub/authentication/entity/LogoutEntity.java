package com.rentigohub.authentication.entity;

import com.rentigohub.common.entity.SoftDeletableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "logout")
public class LogoutEntity extends SoftDeletableEntity {

    @Column(name = "TOKEN", nullable = false, length = 1000, unique = false)
    private String token;
    private boolean revoked;

}
