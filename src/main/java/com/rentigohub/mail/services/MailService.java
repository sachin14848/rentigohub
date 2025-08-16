package com.rentigohub.mail.services;

import com.rentigohub.mail.dto.MailDto;
import com.rentigohub.mail.dto.OtpResDto;
import com.rentigohub.mail.mailPubAndSub.MailSendDto;
import com.rentigohub.mail.mailPubAndSub.PublishMail;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class MailService {

    private final JavaMailSender javaMailSender;
    private final PublishMail mail;

    public OtpResDto sendEmail(@Valid MailDto mailDto, String otp) {
        mail.publishMessage(MailSendDto.builder()
                .subject("One Time Password")
                .emailTo(mailDto.getEmailTo())
                .otp(otp)
                .build());
        return OtpResDto.builder()
                .username(mailDto.getEmailTo())
                .build();
    }

}
