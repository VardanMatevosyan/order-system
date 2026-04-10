package com.example.ordering.service.messaging;

public interface MessagePublisher<T> {
    void publish(String topic, String key, T message);
}
