package com.rentigohub.registration.repo;

import com.rentigohub.registration.entity.TempUser;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TempUserRepository extends MongoRepository<TempUser, String> {

    Optional<TempUser> findTopByPhoneAndEmailOrderByOtpCreatedAtDesc(String phone, String email);

    Optional<TempUser> findTopByPhoneOrEmailOrderByOtpCreatedAtDesc(String phone, String email);

}
