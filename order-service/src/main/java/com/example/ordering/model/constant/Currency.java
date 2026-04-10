package com.example.ordering.model.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public enum Currency {

    USD_US("Dollar of United State of America"),
    UAH("Ukrainian hryvna");

    String description;
}
