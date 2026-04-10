package com.example.ordering.service.state_machine;

import com.example.ordering.exception.StateMachineException;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.StateMachineContext;
import org.springframework.statemachine.StateMachineEventResult;
import org.springframework.statemachine.StateMachinePersist;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.persist.StateMachinePersister;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

import static java.util.Objects.nonNull;
import static org.springframework.statemachine.StateMachineSystemConstants.REACTOR_CONTEXT_ERRORS;

@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractStateMachineService<S, E, I> implements StateMachineService<I, E> {

    StateMachineFactory<S, E> stateMachineFactory;
    StateMachinePersister<S, E, I> persister;
    StateMachinePersist<S, E, I> stateMachinePersist;

    @Override
    public void handleEvent(I stateMachineId, Message<E> message, Map<String, Object> variables) {
        var sm = stateMachineFactory.getStateMachine((String)stateMachineId);
        try {
            StateMachineContext<S, E> context = stateMachinePersist.read(stateMachineId);
            if (nonNull(context)) {
                persister.restore(sm, stateMachineId);
            }
            sm.startReactively().block();
            setVariables(sm, variables);
            sendEvent(sm, message);
            persister.persist(sm, stateMachineId);
        } catch (Exception e) {
            log.info("Can't register or restore state machine with id {} ", stateMachineId);
            throw new StateMachineException("Can't register or restore state machine ", e);
        } finally {
            sm.stopReactively();
        }
    }

    private void setVariables(StateMachine<S, E> sm, Map<String, Object> variables) {
        var smVariables = sm.getExtendedState().getVariables();
        smVariables.putAll(variables);
    }


    private void sendEvent(StateMachine<S, E> sm, Message<E> message) {
        var smResult = sm
                .sendEvent(Mono.just(message))
                .blockLast();

        logResultMessage(sm, message, smResult);
    }

    private void logResultMessage(StateMachine<S, E> sm, Message<E> message, StateMachineEventResult<S, E> smResult) {
        var event = message.getPayload();
        var result = nonNull(smResult) ? smResult.getResultType().name() : " without result ";
        var smId = sm.getId();
        var currentState = sm.getState().getId();

        if (isNotAccepted(smResult)) {

            log.warn(
                    "Published event {} was {} for stateMachineId: {}. Current state: {}.",
                    event, result, smId, currentState);
        } else {
            log.info(
                    "Published event {} was {} for stateMachineId: {}. Current state: {}",
                    event, result, smId, currentState);
        }
    }

    private boolean isNotAccepted(StateMachineEventResult<S, E> smEventResult) {
        return nonNull(smEventResult) && smEventResult.getResultType() != StateMachineEventResult.ResultType.ACCEPTED;
    }
}
