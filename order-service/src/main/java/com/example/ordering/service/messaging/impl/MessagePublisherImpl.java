package com.example.ordering.service.messaging.impl;

import com.example.ordering.model.event.SagaEvent;
import com.example.ordering.service.messaging.MessagePublisher;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import static java.util.Objects.nonNull;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class MessagePublisherImpl implements MessagePublisher<String> {

    KafkaTemplate<String, String> publisher;

    @Override
    public void publish(String topic, String key, String payload) {
        log.info("Publishing to Kafka topic={}, key={}", topic, key);
        var sagaEventMessage = buildMessage(topic, key, payload);
        send(topic, sagaEventMessage);
    }

    private void send(String topic, Message<String> sagaEventMessage) {
        publisher
                .send(sagaEventMessage)
                .whenComplete((result, ex) -> {
                    if (nonNull(ex)) {
                        log.error("Failed to publish event to topic {}", topic, ex);
                    } else {
                        log.info("Published event to topic {}, offset: {}", topic, result.getRecordMetadata().offset());
                    }
                });
    }


    private Message<String> buildMessage(String topic, String key, String payload) {
        MessageBuilder<String> messageBuilder = MessageBuilder
                .withPayload(payload)
                .setHeader(KafkaHeaders.TOPIC, topic)
                .setHeader(KafkaHeaders.KEY, key)
                .setHeader("orderId", key);
        return messageBuilder.build();
    }

}
