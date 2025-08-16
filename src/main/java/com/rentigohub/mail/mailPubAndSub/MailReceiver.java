package com.rentigohub.mail.mailPubAndSub;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MailReceiver implements MessageListener {

    private final JavaMailSender mailSender;
//    private final Jackson3JsonRedisSerializer<MailSendDto> serializer;

    @Autowired
    public MailReceiver(JavaMailSender mailSender) {
        this.mailSender = mailSender;
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            // Deserialize the MimeMessage using the configured Redis
            MailSendDto mailSendDto = (MailSendDto) RedisSerializer.json().deserialize(message.getBody());
            MimeMessage mimeMessage1 = mailSender.createMimeMessage();
            log.info("Message : {}", mailSendDto);
            assert mailSendDto != null;
            mailSenderHelper(mimeMessage1, mailSendDto);
            mailSender.send(mimeMessage1);
        } catch (Exception e) {
            log.error("Failed to deserialize MimeMessage : {}", e.getMessage());
        }
    }

    private void mailSenderHelper(MimeMessage message, MailSendDto mailSendDto) throws MessagingException {
        MimeMessageHelper mimeMessage = new MimeMessageHelper(message, true);
        mimeMessage.setTo(mailSendDto.getEmailTo());
        mimeMessage.setSubject(mailSendDto.getSubject());
        String html = "<p>Dear Customer, <br><br> <strong>" + mailSendDto.getOtp() + "</strong> is your one time password (OTP). Please enter the OTP to proceed. <br><br> Thank you, <br> Team Sachin </p>";
        mimeMessage.setText(html, true);
    }

}
