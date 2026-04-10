package com.example.ordering.model.entity.order;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter(AccessLevel.PRIVATE)
@Builder(toBuilder = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode
public class ShippingAddress {

    @Column(length = 100, nullable = false)
    String country;

    @Column(length = 100, nullable = false)
    String city;

    @Column(length = 200, nullable = false)
    String street;

    @Column(name = "building_number", length = 200, nullable = false)
    Integer buildingNumber;

    @Column(name = "flat_number", length = 200)
    Integer flatNumber;

    @Column(name = "postal_code", length = 100, nullable = false)
    String postalCode;

}
