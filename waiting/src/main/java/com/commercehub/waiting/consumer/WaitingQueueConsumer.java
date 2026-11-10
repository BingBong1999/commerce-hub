package com.commercehub.waiting.consumer;

import com.commercehub.waiting.config.RabbitConfig;
import com.commercehub.waiting.service.AdmissionCapacityManager;
import com.commercehub.waiting.service.AdmissionJwtRegistry;
import com.commercehub.waiting.service.AdmissionJwtService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class WaitingQueueConsumer {

    private final AdmissionCapacityManager capacityManager;
    private final AdmissionJwtService admissionJwtService;
    private final AdmissionJwtRegistry admissionJwtRegistry;

    @RabbitListener(queues = RabbitConfig.WAITING_QUEUE, ackMode = "MANUAL")
    public void consume(Message message, Channel channel) throws Exception {

        String userId = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        log.info("입장 대기: {}", userId);

        capacityManager.acquire();

        try {
            String token = admissionJwtService.issue(userId);
            admissionJwtRegistry.save(userId, token);

            channel.basicAck(deliveryTag, false);

            log.info("입장 허용: {}, 남은 자리: {}", userId, capacityManager.getAvailableCapacity());
        } catch (Exception e) {
            capacityManager.release();
            throw e;
        }
    }
}