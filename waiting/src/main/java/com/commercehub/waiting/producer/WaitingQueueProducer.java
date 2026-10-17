package com.commercehub.waiting.producer;

import com.commercehub.waiting.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WaitingQueueProducer {

    private final RabbitTemplate rabbitTemplate;

    public void send(String sessionId) {

        rabbitTemplate.convertAndSend(
                RabbitConfig.WAITING_QUEUE,
                sessionId
        );
    }
}