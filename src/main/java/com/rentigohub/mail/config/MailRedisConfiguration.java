package com.rentigohub.mail.config;

import com.rentigohub.mail.mailPubAndSub.MailReceiver;
import com.rentigohub.mail.mailPubAndSub.MailSendDto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class MailRedisConfiguration {

    @Bean(name = "otpMail")
    public RedisTemplate<String, MailSendDto> redisTemplatePubSub(RedisConnectionFactory factory) {
        RedisTemplate<String, MailSendDto> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(RedisSerializer.json());
        return template;
    }

    @Bean("otpMailTopic")
    public ChannelTopic channelTopic() {
        return new ChannelTopic("otpMail");
    }

    @Bean("otpMailAdapter")
    public MessageListenerAdapter messageListenerAdapter(MailReceiver receiver) {
        return new MessageListenerAdapter(receiver);
    }

    @Bean("otpMailContainer")
    public RedisMessageListenerContainer messageListenerContainer(RedisConnectionFactory factory,
                                                                  @Qualifier("otpMailAdapter") MessageListenerAdapter adapter,
                                                                  @Qualifier("otpMailTopic") ChannelTopic topic
    ) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(factory);
        container.addMessageListener(adapter, topic);
        return container;
    }


}
