package com.example.ordering.model.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.Set;

@Getter
@AllArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public enum OrderingState {
    PENDING("Order created, awaiting payment"),

    INVENTORY_PROCESSING("Requesting inventory reservation"),
    INVENTORY_RESERVED("Inventory reserved successfully"),
    INVENTORY_FAILED("Inventory reservation failed"),
    INVENTORY_COMPENSATING("Inventory compensating"),

    PAYMENT_COMPLETED("Payment completed"),
    PAYMENT_COMPENSATING("Payment compensating"),
    PAYMENT_COMPENSATED("Payment compensated"),

    ORDER_COMPLETED("Order completed successfully"),
    ORDER_CANCELLED("Order cancelled");


    String description;


    private static final Map<OrderingState, Set<OrderingState>> VALID_TRANSITIONS =
            Map.ofEntries(
                    Map.entry(PENDING, Set.of(INVENTORY_PROCESSING, ORDER_CANCELLED)),
                    Map.entry(INVENTORY_PROCESSING, Set.of(INVENTORY_RESERVED, ORDER_CANCELLED)),
                    Map.entry(INVENTORY_RESERVED, Set.of(PAYMENT_COMPLETED, INVENTORY_COMPENSATING)),
                    Map.entry(PAYMENT_COMPLETED, Set.of(ORDER_COMPLETED, PAYMENT_COMPENSATING)),
                    Map.entry(PAYMENT_COMPENSATING, Set.of(PAYMENT_COMPENSATED)),
                    Map.entry(INVENTORY_COMPENSATING, Set.of(ORDER_CANCELLED)),
                    Map.entry(ORDER_COMPLETED, Set.of()),
                    Map.entry(ORDER_CANCELLED, Set.of()),
                    Map.entry(PAYMENT_COMPENSATED, Set.of())
            );

    public static boolean isValidTransition(OrderingState current, OrderingState target) {
        return VALID_TRANSITIONS
                .getOrDefault(current, Set.of())
                .contains(target);
    }
}
