package com.commercehub.waiting.consumer;

import com.commercehub.waiting.config.RabbitConfig;
import com.commercehub.waiting.service.AdmissionCapacityManager;
import com.commercehub.waiting.service.AdmissionTokenRegistry;
import com.commercehub.waiting.service.AdmissionTokenService;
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

    /* Session MQ */
//    private final SessionRegistry sessionRegistry;
//    private final AdmissionCapacityManager capacityManager;

    /* JWT MQ */
    private final AdmissionCapacityManager capacityManager;
    private final AdmissionTokenService admissionTokenService;
    private final AdmissionTokenRegistry admissionTokenRegistry;

    @RabbitListener(queues = RabbitConfig.WAITING_QUEUE, ackMode = "MANUAL")
    public void consume(Message message, Channel channel) throws Exception {

        /* Session MQ 방식 */
//        String sessionId = new String(message.getBody(), StandardCharsets.UTF_8);
//
//        HttpSession session = sessionRegistry.get(sessionId);
//
//        if (session == null) {
//            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
//            return;
//        }
//
//        log.info("대기: {}", sessionId);
//
//        // 자리가 없으면 여기서 기다림
//        capacityManager.acquire();
//
//        log.info("입장 허용: {}, 남은 자리: {}", sessionId, capacityManager.getAvailableCapacity());
//
//        // 실제 입장 허용
//        session.setAttribute("waiting", false);
//        session.setAttribute("admitted", true);
//
//        // MQ에서 이 사람 제거
//        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);


        String userId = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        log.info("입장 대기: {}", userId);

        capacityManager.acquire();

        try {
            String token = admissionTokenService.issue(userId);
            admissionTokenRegistry.save(userId, token);

            channel.basicAck(deliveryTag, false);

            log.info("입장 허용: {}, 남은 자리: {}", userId, capacityManager.getAvailableCapacity());
        } catch (Exception e) {
            capacityManager.release();
            throw e;
        }
    }
}