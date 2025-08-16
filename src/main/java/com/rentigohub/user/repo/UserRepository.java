package com.rentigohub.user.repo;

import com.rentigohub.common.repo.SoftDeleteRepository;
import com.rentigohub.user.entity.UserEntity;

import java.util.Optional;

public interface UserRepository extends SoftDeleteRepository<UserEntity, Long> {

    boolean existsByEmail(String emailId);

    boolean existsByPhoneNo(String phone);

    Optional<UserEntity> findByEmail(String email);

}
