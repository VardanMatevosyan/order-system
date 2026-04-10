package com.example.ordering.model.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShippingAddressDto {
    String country;
    String city;
    String street;
    Integer buildingNumber;
    Integer flatNumber;
    String postalCode;
}