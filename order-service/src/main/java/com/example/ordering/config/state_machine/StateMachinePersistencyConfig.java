package com.example.ordering.config.state_machine;

import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.data.jpa.JpaPersistingStateMachineInterceptor;
import org.springframework.statemachine.data.jpa.JpaStateMachineRepository;
import org.springframework.statemachine.persist.DefaultStateMachinePersister;
import org.springframework.statemachine.persist.StateMachinePersister;
import org.springframework.statemachine.persist.StateMachineRuntimePersister;
import org.springframework.statemachine.service.DefaultStateMachineService;
import org.springframework.statemachine.service.StateMachineService;

@Configuration
@RequiredArgsConstructor
@Profile({"jpa"})
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class StateMachinePersistencyConfig {


    /**
     * This uses the built-in JpaStateMachineRepository to handle DB operations.
     * It acts as an interceptor that can auto-save state after transitions.
     */
    @Bean
    public StateMachineRuntimePersister<OrderingState, OrderingEvent, String> stateMachineRuntimePersister(
            JpaStateMachineRepository jpaStateMachineRepository) {
        return new JpaPersistingStateMachineInterceptor<>(jpaStateMachineRepository);
    }

    /**
     * This is the high-level API to use in service to call
     * .restore(sm, id) and .persist(sm, id).
     */
    @Bean
    public StateMachinePersister<OrderingState, OrderingEvent, String> stateMachinePersister(
            StateMachineRuntimePersister<OrderingState, OrderingEvent, String> stateMachineRuntimePersister) {
        return new DefaultStateMachinePersister<>(stateMachineRuntimePersister);
    }

    @Bean
    public StateMachineService<OrderingState, OrderingEvent> stateMachineService(
            StateMachineFactory<OrderingState, OrderingEvent> stateMachineFactory,
            StateMachineRuntimePersister<OrderingState, OrderingEvent, String> stateMachineRuntimePersister) {
        return new DefaultStateMachineService<>(stateMachineFactory, stateMachineRuntimePersister);
    }

}
