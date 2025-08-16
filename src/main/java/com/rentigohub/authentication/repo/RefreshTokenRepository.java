package com.rentigohub.authentication.repo;

import com.rentigohub.authentication.entity.RefreshTokenEntity;
import com.rentigohub.common.repo.SoftDeleteRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends SoftDeleteRepository<RefreshTokenEntity, Long> {

    Optional<RefreshTokenEntity> findByRefreshTokenAndIsDeletedFalse(String refreshToken);

}
