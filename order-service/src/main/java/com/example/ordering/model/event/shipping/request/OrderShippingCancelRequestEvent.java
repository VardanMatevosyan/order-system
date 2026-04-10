package com.example.ordering.model.event.shipping.request;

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
public class OrderShippingCancelRequestEvent extends SagaEvent {

    // shipping cancel event fields


    public OrderShippingCancelRequestEvent(String orderId, String userId) {
        super(orderId, userId);
    }

}
