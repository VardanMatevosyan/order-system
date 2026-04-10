package com.example.ordering.state_machine.action.process;

import com.example.ordering.exception.DuplicateEventException;
import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.model.dto.OrderPurchaseRequestDto;
import com.example.ordering.model.dto.ProductDto;
import com.example.ordering.model.dto.ShippingAddressDto;
import com.example.ordering.model.entity.IdempotencyKey;
import com.example.ordering.model.entity.order.Order;
import com.example.ordering.model.entity.order.OrderItem;
import com.example.ordering.model.entity.order.ShippingAddress;
import com.example.ordering.service.common.IdempotencyService;
import com.example.ordering.service.common.OrderService;
import com.example.ordering.util.ObjectTransformMapper;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class CreateOrderAction implements Action<OrderingState, OrderingEvent> {

    OrderService orderService;
    IdempotencyService idempotencyService;
    ObjectTransformMapper objectTransformMapper;

    @Override
    @Transactional
    public void execute(StateContext<OrderingState, OrderingEvent> context) {
        log.info("Creating order");
        var sm = context.getStateMachine();
        var variables = sm.getExtendedState().getVariables();
        var orderKey = (String) context.getMessageHeader("idempotencyKey");
        var requestPayload = transformToRequestPayload(context);
        var orderId = (String) variables.get("orderId");

        IdempotencyKey idempotencyKey;
        try {
            idempotencyKey = idempotencyService.create(orderKey, orderId, requestPayload);
        } catch (DuplicateEventException e) {
            log.warn("Duplicate event: {}", e.getMessage());
            return;
        }

        try {
            var order = buildOrder(variables);
            var saved = orderService.create(order);
            var response = objectTransformMapper.serialize(saved);
            idempotencyService.markCompleted(idempotencyKey.getId(), response);
            log.info("Order created with id {}", orderId);
        } catch (DuplicateEventException e) {
            log.warn("Duplicate request: {}", e.getMessage());
        } catch (Exception e) {
            log.error(
                    "Failed to create order entity with id {}. Setting the state to ORDER_CANCELED .Exception is {}",
                    orderId, e.getMessage());
            sm.sendEvent(Mono.just(buildMessage(OrderingEvent.ORDER_CREATION_FAILED))).blockLast();
            idempotencyService.markFailed(idempotencyKey.getId(), e.getMessage());
            throw e;
        }

        log.info("Created order with id {}", orderId);
    }

    private String transformToRequestPayload(StateContext<OrderingState, OrderingEvent> context) {
        var requestDto = (OrderPurchaseRequestDto) context
                .getMessageHeader(OrderPurchaseRequestDto.class.getCanonicalName());
        return objectTransformMapper.serialize(requestDto);
    }

    // move to mapper
    private Order buildOrder(Map<Object, Object> variables) {
        var orderId = (String) variables.get("orderId");
        var userId = (String) variables.get("userId");
        var shippingAddressesDto = (ShippingAddressDto) variables.get("shippingAddress");
        var orderItems = buildOrderItems(variables);

        return Order.builder()
                .id(UUID.fromString(orderId))
                .status(OrderingState.PENDING)
                .userId(UUID.fromString(userId))
                .shippingAddress(mapToEntity(shippingAddressesDto))
                .orderItems(orderItems)
                .build();
    }

    private List<OrderItem> buildOrderItems(Map<Object, Object> variables) {
        List<ProductDto> products = (List<ProductDto>) variables.get("products");
        var orderId = (String) variables.get("orderId");
        return products.stream()
                .map(p -> buildOrderItem(p, orderId))
                .toList();
    }

    private OrderItem buildOrderItem(ProductDto product, String orderId) {
        return OrderItem.builder()
                .price(product.getPrice())
                .orderId(UUID.fromString(orderId))
                .productId(UUID.fromString(product.getProductId()))
                .quantity(product.getQuantity())
                .build();
    }

    // move later to mapper class
    private ShippingAddress mapToEntity(ShippingAddressDto shippingAddressesDto) {
        return ShippingAddress.builder()
                .country(shippingAddressesDto.getCountry())
                .city(shippingAddressesDto.getCity())
                .street(shippingAddressesDto.getStreet())
                .postalCode(shippingAddressesDto.getPostalCode())
                .buildingNumber(shippingAddressesDto.getBuildingNumber())
                .flatNumber(shippingAddressesDto.getFlatNumber())
                .build();
    }

    private Message<OrderingEvent> buildMessage(OrderingEvent event) {
        return MessageBuilder.createMessage(
                event,
                new MessageHeaders(Map.of(MessageHeaders.TIMESTAMP, System.currentTimeMillis())));
    }

}
