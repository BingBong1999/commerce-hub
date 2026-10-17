package com.commercehub.waiting.consumer;

import com.commercehub.waiting.config.RabbitConfig;
import com.commercehub.waiting.service.AdmissionCapacityManager;
import com.commercehub.waiting.session.SessionRegistry;
import com.rabbitmq.client.Channel;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class WaitingQueueConsumer {

    private final SessionRegistry sessionRegistry;
    private final AdmissionCapacityManager capacityManager;

    @RabbitListener(queues = RabbitConfig.WAITING_QUEUE, ackMode = "MANUAL")
    public void consume(Message message, Channel channel) throws Exception {

        String sessionId = new String(message.getBody(), StandardCharsets.UTF_8);

        HttpSession session = sessionRegistry.get(sessionId);

        if (session == null) {
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            return;
        }

        // 자리가 없으면 여기서 기다림
        capacityManager.acquire();

        // 실제 입장 허용
        session.setAttribute("waiting", false);
        session.setAttribute("admitted", true);

        // MQ에서 이 사람 제거
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }
}