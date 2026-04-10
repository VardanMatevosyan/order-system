package com.example.ordering.util;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
//import tools.jackson.core.JacksonException;
//import tools.jackson.databind.ObjectMapper;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class ObjectTransformMapper {

    ObjectMapper objectMapper;

    public String serialize(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JacksonException e) {
            throw new IllegalStateException("Failed to serialize object: " + object.getClass().getSimpleName(), e);
        }
    }

    public Object deserialize(String payload, Class<?> type) {
        try {
            return objectMapper.readValue(payload, type);
        } catch (JacksonException e) {
            throw new IllegalStateException("Failed to deserialize payload: " + payload, e);
        }
    }
}
