package com.rentigohub.mail.controller;

import com.rentigohub.common.dto.CommonResponseDto;
import com.rentigohub.mail.dto.MailDto;
import com.rentigohub.mail.dto.OtpResDto;
import com.rentigohub.mail.services.MailService;
import com.rentigohub.utils.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/test")
public class TestMailController {
    private final MailService mailService;

    @GetMapping
    public ResponseEntity<CommonResponseDto<OtpResDto>> testMail(@RequestBody MailDto req, HttpServletRequest request){
//        OtpResDto data =  mailService.sendEmail(req, "000000");
        return ResponseUtil.buildSuccessResponse(null, "Mail Sent Successfully", request);
    }
}
