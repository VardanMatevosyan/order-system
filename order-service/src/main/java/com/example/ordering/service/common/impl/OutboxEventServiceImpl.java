package com.example.ordering.service.common.impl;

import com.example.ordering.model.entity.OutboxEvent;
import com.example.ordering.repository.OutboxEventRepository;
import com.example.ordering.service.common.OutboxEventService;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class OutboxEventServiceImpl implements OutboxEventService {

    final OutboxEventRepository outboxEventRepository;

    @Override
    @Transactional
    public OutboxEvent create(OutboxEvent outboxEvent) {
        return outboxEventRepository.save(outboxEvent);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public List<OutboxEvent> findUnpublished(Integer limit, Integer maxRetries) {
        return outboxEventRepository.findAllUnpublishedEventsForUpdateWithSkipLocked(limit, maxRetries);
    }

    @Transactional(readOnly = true)
    public long countDeadLettered(Integer maxRetries) {
        return outboxEventRepository.countDeadLettered(maxRetries);
    }

}
