package com.example.ordering.model.event;

import com.example.ordering.model.event.constant.ReplyEventResultState;
import com.example.ordering.model.event.inventory.reply.InventoryOrderProductReleaseReplyEvent;
import com.example.ordering.model.event.inventory.reply.InventoryOrderProductReserveReplyEvent;
import com.example.ordering.model.event.inventory.request.OrderInventoryProductReleaseRequestEvent;
import com.example.ordering.model.event.inventory.request.OrderInventoryProductReserveRequestEvent;
import com.example.ordering.model.event.payment.reply.PaymentOrderProcessReplyEvent;
import com.example.ordering.model.event.payment.reply.PaymentOrderRefundReplyEvent;
import com.example.ordering.model.event.payment.request.OrderPaymentProcessRequestEvent;
import com.example.ordering.model.event.payment.request.OrderPaymentRefundRequestEvent;
import com.example.ordering.model.event.shipping.reply.ShippingOrderCancelReplyEvent;
import com.example.ordering.model.event.shipping.reply.ShippingOrderScheduleReplyEvent;
import com.example.ordering.model.event.shipping.request.OrderShippingCancelRequestEvent;
import com.example.ordering.model.event.shipping.request.OrderShippingScheduleRequestEvent;
import com.example.ordering.util.UuidGenerator;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        // inventory saga events mapping
        @JsonSubTypes.Type(
                value = OrderInventoryProductReserveRequestEvent.class,
                name = "OrderInventoryProductReserveRequestEvent"),
        @JsonSubTypes.Type(
                value = OrderInventoryProductReleaseRequestEvent.class,
                name = "OrderInventoryProductReleaseRequestEvent"),
        @JsonSubTypes.Type(
                value = InventoryOrderProductReserveReplyEvent.class,
                name = "InventoryOrderProductReserveReplyEvent"),
        @JsonSubTypes.Type(
                value = InventoryOrderProductReleaseReplyEvent.class,
                name = "InventoryOrderProductReleaseReplyEvent"),

        // payment saga events mapping
        @JsonSubTypes.Type(
                value = PaymentOrderProcessReplyEvent.class,
                name = "PaymentOrderProcessReplyEvent"),
        @JsonSubTypes.Type(
                value = PaymentOrderRefundReplyEvent.class,
                name = "PaymentOrderRefundReplyEvent"),
        @JsonSubTypes.Type(
                value = OrderPaymentProcessRequestEvent.class,
                name = "OrderPaymentProcessRequestEvent"),
        @JsonSubTypes.Type(
                value = OrderPaymentRefundRequestEvent.class,
                name = "OrderPaymentRefundRequestEvent"),

        // shipping saga events mapping
        @JsonSubTypes.Type(
                value = OrderShippingScheduleRequestEvent.class,
                name = "OrderShippingScheduleRequestEvent"),
        @JsonSubTypes.Type(
                value = OrderShippingCancelRequestEvent.class,
                name = "OrderShippingCancelRequestEvent"),
        @JsonSubTypes.Type(
                value = ShippingOrderScheduleReplyEvent.class,
                name = "ShippingOrderScheduleReplyEvent"),
        @JsonSubTypes.Type(
                value = ShippingOrderCancelReplyEvent.class,
                name = "ShippingOrderCancelReplyEvent")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class SagaEvent implements Serializable {
    protected String eventId;
    protected String userId;
    protected String orderId;
    protected LocalDateTime timestamp;

    protected SagaEvent(String orderId, String userId) {
        this.orderId = orderId;
        this.userId = userId;
        this.eventId = UuidGenerator.generate7();
        this.timestamp = LocalDateTime.now();
    }
}
