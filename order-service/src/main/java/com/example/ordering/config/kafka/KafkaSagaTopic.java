package com.example.ordering.config.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class KafkaSagaTopic {

    private static String ENV;

    @Value("${kafka.topic.env-prefix}")
    public void setEnv(String env) {
        ENV = env;
    }

    // inventory topics
    public static String getOrderInventoryProductReserveRequest() {
        log.info("ENV value {}", ENV);
        return ENV + ".order-inventory.product.reserve.request.topic";
    }

    public static String getOrderInventoryProductReleaseRequest() {
        return ENV + ".order-inventory.product.release.request.topic";
    }

    public static String getInventoryOrderProductReserveReply() {
        return ENV + ".inventory-order.product.reserve.reply.topic";
    }

    public static String getInventoryOrderProductReleaseReply() {
        return ENV + ".inventory-order.product.release.reply.topic";
    }

    // payment topics
    public static String getOrderPaymentProcessRequest() {
        return ENV + ".order-payment.order.process.request.topic";
    }

    public static String getOrderPaymentRefundRequest() {
        return ENV + ".order-payment.order.refund.request.topic";
    }

    public static String getPaymentOrderProcessReply() {
        return ENV + ".payment-order.order.process.reply.topic";
    }

    public static String getPaymentOrderRefundReply() {
        return ENV + ".payment-order.order.refund.reply.topic";
    }

    // shipping topics
    public static String getOrderShippingScheduleRequest() {
        return ENV + ".order-shipping.order.schedule.request.topic";
    }

    public static String getOrderShippingCancelRequest() {
        return ENV + ".order-shipping.order.cancel.request.topic";
    }

    public static String getShippingOrderScheduleReply() {
        return ENV + ".shipping-order.order.schedule.reply.topic";
    }

    public static String getShippingOrderCancelReply() {
        return ENV + ".shipping-order.order.cancel.reply.topic";
    }

}
