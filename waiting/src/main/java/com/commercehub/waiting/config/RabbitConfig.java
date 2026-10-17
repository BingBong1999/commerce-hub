package com.commercehub.waiting.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String WAITING_QUEUE = "waiting.queue";

    @Bean
    public Queue waitingQueue() {
        return QueueBuilder
                .durable(WAITING_QUEUE)
                .build();
    }
}