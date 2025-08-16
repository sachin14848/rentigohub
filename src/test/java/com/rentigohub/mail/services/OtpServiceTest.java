package com.rentigohub.mail.services;

import com.rentigohub.mail.dto.MailDto;
import com.rentigohub.mail.dto.OtpResDto;
import com.rentigohub.mail.mailPubAndSub.MailSendDto;
import com.rentigohub.mail.mailPubAndSub.PublishMail;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class OtpServiceTest {

    @Mock
    private PublishMail mail;

    @InjectMocks
    private MailService otpService; // replace with actual class name

    @Test
    public void testSendEmail_validEmail_publishesOtpAndReturnsResponse() {
        // Arrange
        MailDto mailDto = new MailDto();
        mailDto.setEmailTo("sachim888777@gmail.com");
        String token = "dummy-token";

        // Act
        OtpResDto response = otpService.sendEmail(mailDto, "000000");

        // Assert
        ArgumentCaptor<MailSendDto> captor = ArgumentCaptor.forClass(MailSendDto.class);
        verify(mail, times(1)).publishMessage(captor.capture());

        MailSendDto sent = captor.getValue();
        assertEquals("sachim888777@gmail.com", sent.getEmailTo());
        assertEquals("One Time Password", sent.getSubject());
        assertNotNull(sent.getOtp());
        assertEquals(6, sent.getOtp().length()); // assuming it's a 6-digit OTP

        assertEquals("sachim888777@gmail.com", response.getToken());
    }
}
