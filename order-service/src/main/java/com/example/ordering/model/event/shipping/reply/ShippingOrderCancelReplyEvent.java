package com.example.ordering.model.event.shipping.reply;

import com.example.ordering.model.event.SagaEvent;
import com.example.ordering.model.event.constant.ReplyEventResultState;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@ToString
@NoArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class ShippingOrderCancelReplyEvent extends SagaEvent {

    // shipping cancel reply event fields
    ReplyEventResultState replyEventResultState;

    public ShippingOrderCancelReplyEvent(String orderId, String userId,
                                         ReplyEventResultState replyEventResultState) {
        super(orderId, userId);
        this.replyEventResultState = replyEventResultState;
    }

}
