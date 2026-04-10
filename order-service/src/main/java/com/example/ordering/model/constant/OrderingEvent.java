package com.example.ordering.model.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public enum OrderingEvent {
    ORDER_CREATION_FAILED("Order creation failed"),

    INVENTORY_RESERVE("Inventory reservation requested"),
    INVENTORY_PROCESSED("Inventory products reserved"),
    INVENTORY_FAILED("Inventory failed"),
    INVENTORY_COMPENSATED("Inventory compensated"),

    PAYMENT_PROCESSED("Payment processed"),
    PAYMENT_FAILED("Payment failed"),
    PAYMENT_COMPENSATED("Payment compensated"),

    SHIPPING_PROCESSED("Shipping processed"),
    SHIPPING_FAILED("Shipping failed to schedule");

    String description;

}
