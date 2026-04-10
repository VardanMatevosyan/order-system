package com.example.ordering.config.kafka;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Profile("local")
public class KafkaTopicsConfig {



    @Bean
    public NewTopic inventoryOrderReleaseReply() {
        return new NewTopic(KafkaSagaTopic.getInventoryOrderProductReleaseReply(), 3, (short) 1);
    }

    @Bean
    public NewTopic inventoryOrderReserveReply() {
        return new NewTopic(KafkaSagaTopic.getInventoryOrderProductReserveReply(), 3, (short) 1);
    }

    @Bean
    public NewTopic orderInventoryReleaseRequest() {
        return new NewTopic(KafkaSagaTopic.getOrderInventoryProductReserveRequest(), 3, (short) 1);
    }

    @Bean
    public NewTopic orderInventoryReserveRequest() {
        return new NewTopic(KafkaSagaTopic.getOrderInventoryProductReleaseRequest(), 3, (short) 1);
    }

    @Bean
    public NewTopic orderPaymentProcessRequest() {
        return new NewTopic(KafkaSagaTopic.getOrderPaymentProcessRequest(), 3, (short) 1);
    }

    @Bean
    public NewTopic orderPaymentRefundRequest() {
        return new NewTopic(KafkaSagaTopic.getOrderPaymentRefundRequest(), 3, (short) 1);
    }

    @Bean
    public NewTopic paymentOrderProcessReply() {
        return new NewTopic(KafkaSagaTopic.getPaymentOrderProcessReply(), 3, (short) 1);
    }

    @Bean
    public NewTopic paymentOrderRefundReply() {
        return new NewTopic(KafkaSagaTopic.getPaymentOrderRefundReply(), 3, (short) 1);
    }

    @Bean
    public NewTopic orderShippingScheduleRequest() {
        return new NewTopic(KafkaSagaTopic.getOrderShippingScheduleRequest(), 3, (short) 1);
    }

    @Bean
    public NewTopic orderShippingCancelRequest() {
        return new NewTopic(KafkaSagaTopic.getOrderShippingCancelRequest(), 3, (short) 1);
    }

    @Bean
    public NewTopic shippingOrderScheduleReply() {
        return new NewTopic(KafkaSagaTopic.getShippingOrderScheduleReply(), 3, (short) 1);
    }

    @Bean
    public NewTopic shippingOrderCancelReply() {
        return new NewTopic(KafkaSagaTopic.getShippingOrderCancelReply(), 3, (short) 1);
    }

    @Bean
    public NewTopic sagaDlqTopic() {
        return new NewTopic("saga-dlq", 3, (short) 1);
    }

}
