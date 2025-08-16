package com.rentigohub.authentication.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rentigohub.common.entity.SoftDeletableEntity;
import com.rentigohub.user.entity.UserEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
@Entity
@Table(name = "refresh_tokens")
public class RefreshTokenEntity extends SoftDeletableEntity {

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "USER_ID", referencedColumnName = "ID")
   @JsonIgnore
   private UserEntity user;
   @Column(name = "REFRESH_TOKEN", nullable = false, length = 1000, unique = false)
   private String refreshToken;
   private boolean isRevoked;
   private String domainName;


}
