package com.example.ordering.repository;

import com.example.ordering.model.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    @Query(
            value = """ 
                    SELECT * FROM orders.outbox_events AS oe 
                    WHERE oe.published = false AND oe.retry_count < :maxRetries 
                    ORDER BY oe.created_at ASC 
                    LIMIT :limit 
                    FOR UPDATE SKIP LOCKED; 
                    """,
            nativeQuery = true
    )
    List<OutboxEvent> findAllUnpublishedEventsForUpdateWithSkipLocked(Integer limit, Integer maxRetries);


    @Query("SELECT COUNT(oe) FROM OutboxEvent oe WHERE oe.published = false AND oe.retryCount >= :maxRetries")
    long countDeadLettered(Integer maxRetries);

}
