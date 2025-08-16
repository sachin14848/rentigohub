package com.rentigohub.authentication.repo;

import com.rentigohub.authentication.entity.LogoutEntity;
import com.rentigohub.common.repo.SoftDeleteRepository;

import java.util.Optional;

public interface LogoutRepository extends SoftDeleteRepository<LogoutEntity, Long> {
    Optional<LogoutEntity> findByToken(String token);
}
