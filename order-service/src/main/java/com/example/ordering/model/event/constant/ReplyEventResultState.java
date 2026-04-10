package com.example.ordering.model.event.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public enum ReplyEventResultState {
    FAILED("Failed to process event"),
    SUCCESS("Successfully process event");

    String description;
}
