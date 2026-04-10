package com.example.ordering.service.common.impl;

import com.example.ordering.exception.DataAccessEntityException;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.model.entity.order.Order;
import com.example.ordering.repository.OrderRepository;
import com.example.ordering.service.common.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class OrderServiceImpl implements OrderService {

    OrderRepository orderRepository;

    @Override
    @Transactional
    public Order create(Order order) {
        return orderRepository.save(order);
    }

    @Override
    @Retryable(
            retryFor = OptimisticLockingFailureException.class,
            backoff = @Backoff(delay = 100L, multiplier = 2.0, random = true),
            maxAttempts = 3)
    @Transactional
    public void updateState(String orderId, OrderingState newState) {
        log.debug("Updating order state: orderId={}, newState={}", orderId, newState);

        var order = findOrder(orderId);
        var currentState = order.getStatus();

        if (currentState.equals(newState)) {
            log.warn("Order orderId={} is already in state={}, skipping update", orderId, newState);
            return;
        }

        if (!OrderingState.isValidTransition(currentState, newState)) {
            throw new IllegalStateException(
                    "Invalid state transition for orderId=%s:from %s to %s".formatted(orderId, currentState, newState));
        }

        order.setStatus(newState);
        log.info("Order state updated: orderId={}, from={}, to={}", orderId, currentState, newState);


    }

    @Override
    @Retryable(
            retryFor = OptimisticLockingFailureException.class,
            backoff = @Backoff(delay = 100L, multiplier = 2.0),
            maxAttempts = 3)
    @Transactional
    public void updateTotalPrice(String orderId, BigDecimal newTotalPrice) {
        log.debug("Updating order total price: orderId={}, totalPrice={}", orderId, newTotalPrice);

        var order = findOrder(orderId);

        if (newTotalPrice.equals(order.getTotalPrice())) {
            log.warn(
                    "Order's totalPrise was already updated. orderId={}, totalPrice={}, skipping update",
                    orderId, newTotalPrice);
            return;
        }

        order.setTotalPrice(newTotalPrice);

        log.info("Order total price updated: orderId={}, totalPrice={}", orderId, newTotalPrice);
    }

    private Order findOrder(String orderId) {
        return orderRepository
                .findById(UUID.fromString(orderId))
                .orElseThrow(
                        () -> new DataAccessEntityException("Order not found by id: orderId=" + orderId));
    }

    @Recover
    public void handleOrderStateFinalFailure(
            OptimisticLockingFailureException e, String orderId, OrderingState newState) {
        log.warn("Optimistic lock retries exhausted: orderId={}, attemptedState={}", orderId, newState);
        throw new DataAccessEntityException("Failed to update order state after all retries: " + orderId, e);
    }

    @Recover
    public void handleTotalPriceFinalFailure
            (OptimisticLockingFailureException e, String orderId, BigDecimal totalPrice) {
        log.warn("Optimistic lock retries exhausted: orderId={}, totalPrice={}", orderId, totalPrice);
        throw new DataAccessEntityException("Failed to update order total price after all retries: " + orderId, e);
    }


}
