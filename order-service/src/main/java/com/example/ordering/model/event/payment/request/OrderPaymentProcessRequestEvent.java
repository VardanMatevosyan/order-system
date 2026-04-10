package com.example.ordering.model.event.payment.request;

import com.example.ordering.model.constant.Currency;
import com.example.ordering.model.event.SagaEvent;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@NoArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class OrderPaymentProcessRequestEvent extends SagaEvent {

    BigDecimal totalAmount;
    Currency currency;

    public OrderPaymentProcessRequestEvent(String orderId, String userId, BigDecimal totalAmount, Currency currency) {
        super(orderId, userId);
        this.totalAmount = totalAmount;
        this.currency = currency;
    }
}
