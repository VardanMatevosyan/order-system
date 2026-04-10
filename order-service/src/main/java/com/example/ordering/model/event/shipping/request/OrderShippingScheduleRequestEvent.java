package com.example.ordering.model.event.shipping.request;

import com.example.ordering.model.dto.ProductDto;
import com.example.ordering.model.event.SagaEvent;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class OrderShippingScheduleRequestEvent extends SagaEvent {

    List<ProductDto> products;


    public OrderShippingScheduleRequestEvent(String orderId, String userId, List<ProductDto> products) {
        super(orderId, userId);
        this.products = products;
    }

}
