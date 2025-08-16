package com.rentigohub.mail.mailPubAndSub;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PublishMail {

    private final RedisTemplate<String, MailSendDto> receiverTemplate;
    private final ChannelTopic topic;

    @Autowired
    public PublishMail(@Qualifier("otpMail") RedisTemplate<String, MailSendDto> receiverTemplate,
                       @Qualifier("otpMailTopic") ChannelTopic topic) {
        this.receiverTemplate = receiverTemplate;
        this.topic = topic;
    }


    public void publishMessage(MailSendDto message) {
        log.info("Publisher Message : {}", message);
        receiverTemplate.convertAndSend(topic.getTopic(), message);
    }

}
