package com.example.ordering.model.dto;

import com.example.ordering.model.constant.Currency;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;


@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderPurchaseRequestDto {
    String userId;
    List<ProductDto> products;
    BigDecimal totalAmount;
    Currency currency;
    ShippingAddressDto shippingAddressDto;
}