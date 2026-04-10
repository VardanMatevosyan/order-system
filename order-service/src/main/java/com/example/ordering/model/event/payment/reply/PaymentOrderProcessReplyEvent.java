package com.example.ordering.model.event.payment.reply;

import com.example.ordering.model.event.constant.ReplyEventResultState;
import com.example.ordering.model.event.SagaEvent;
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
public class PaymentOrderProcessReplyEvent  extends SagaEvent {

    String transactionId;
    ReplyEventResultState replyEventResultState;

    public PaymentOrderProcessReplyEvent(String orderId, String userId,
                                         ReplyEventResultState replyEventResultState, String transactionId) {
        super(orderId, userId);
        this.transactionId = transactionId;
        this.replyEventResultState = replyEventResultState;
    }

}
