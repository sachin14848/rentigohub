package com.rentigohub.mail.mailPubAndSub;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MailSendDto {

    private String emailTo;
    private String subject;
    private String message;
    private String otp;

}
