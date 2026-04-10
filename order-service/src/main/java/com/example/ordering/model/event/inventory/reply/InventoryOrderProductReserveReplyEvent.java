package com.example.ordering.model.event.inventory.reply;

import com.example.ordering.model.constant.Currency;
import com.example.ordering.model.event.constant.ReplyEventResultState;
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
public final class InventoryOrderProductReserveReplyEvent extends SagaEvent {

    BigDecimal totalPrice;
    Currency currency;
    ReplyEventResultState replyEventResultState;

    public InventoryOrderProductReserveReplyEvent(String orderId, String userId,
                                                  ReplyEventResultState replyEventResultState,
                                                  BigDecimal totalPrice,
                                                  Currency currency) {
        super(orderId, userId);
        this.totalPrice = totalPrice;
        this.currency = currency;
        this.replyEventResultState = replyEventResultState;
    }

}
