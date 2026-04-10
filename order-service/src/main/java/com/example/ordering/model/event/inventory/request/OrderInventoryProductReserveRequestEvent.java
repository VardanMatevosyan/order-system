package com.example.ordering.model.event.inventory.request;

import com.example.ordering.model.dto.ProductDto;
import com.example.ordering.model.event.SagaEvent;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public final class OrderInventoryProductReserveRequestEvent extends SagaEvent {

    @Setter(AccessLevel.PRIVATE)
    List<ProductDto> products;

    public OrderInventoryProductReserveRequestEvent(String orderId, String userId, List<ProductDto> products) {
        super(orderId, userId);
        this.products = products;
    }

    public List<ProductDto> getProducts() {
        return Collections.unmodifiableList(products);
    }

}
