package com.example.ordering.model.event.inventory.reply;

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
public final class InventoryOrderProductReleaseReplyEvent extends SagaEvent {

    ReplyEventResultState replyEventResultState;

    public InventoryOrderProductReleaseReplyEvent(String orderId, String userId,
                                                  ReplyEventResultState replyEventResultState) {
        super(orderId, userId);
        this.replyEventResultState = replyEventResultState;
    }

}
