package com.rentigohub.registration.entity;

import com.rentigohub.user.entity.Role;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Document(collection = "temp_user")
public class TempUser {

    @Id
    private String id;

    private String username;
    private String phone;
    private String email;
    private String referralCode;
    private Boolean acceptedTermsAndConditions;

    private String otp;         // Store current OTP
    private String token;       // Store generated token
    private Set<Role> roles = new HashSet<>();


    @Indexed(name = "expiry_index", expireAfter = "5m")
    private Date expiryDate;

    @Indexed(name = "otp_created_at_ttl", expireAfter = "60s")  // Expires in 60s
    private Date otpCreatedAt;

}
