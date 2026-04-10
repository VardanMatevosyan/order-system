package com.example.ordering.service.state_machine.event.impl.compensation;

import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.model.event.inventory.reply.InventoryOrderProductReleaseReplyEvent;
import com.example.ordering.model.event.payment.reply.PaymentOrderRefundReplyEvent;
import com.example.ordering.service.state_machine.AbstractStateMachineService;
import com.example.ordering.service.state_machine.event.EventStateMachineService;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachinePersist;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.persist.StateMachinePersister;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

import static com.example.ordering.model.event.constant.ReplyEventResultState.SUCCESS;

@Service
@Qualifier("paymentOrderRefundReplyStateMachineServiceImpl")
@Slf4j
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class PaymentOrderRefundReplyStateMachineServiceImpl
        extends AbstractStateMachineService<OrderingState, OrderingEvent, String>
        implements EventStateMachineService<PaymentOrderRefundReplyEvent> {


    public PaymentOrderRefundReplyStateMachineServiceImpl(
            StateMachineFactory<OrderingState, OrderingEvent> stateMachineFactory,
            StateMachinePersister<OrderingState, OrderingEvent, String> persister,
            StateMachinePersist<OrderingState, OrderingEvent, String> stateMachinePersist) {
        super(stateMachineFactory, persister, stateMachinePersist);
    }

    @Override
    public void processEvent(PaymentOrderRefundReplyEvent event) {
        var orderId = event.getOrderId();
        var message = buildSagaEvent();
        var variables = getVariables(event);

        if (SUCCESS.equals(event.getReplyEventResultState())) {
            handleEvent(orderId, message, variables);
            log.info("Send event to state machine with event {}", message.getPayload());
        }
    }

    private Message<OrderingEvent> buildSagaEvent() {
        return buildReserveInventoryMessage(OrderingEvent.PAYMENT_COMPENSATED);
    }

    private Map<String, Object> getVariables(PaymentOrderRefundReplyEvent event) {
        return Map.of();
    }

    private Message<OrderingEvent> buildReserveInventoryMessage(OrderingEvent event) {
        return MessageBuilder.createMessage(
                event,
                new MessageHeaders(Map.of(MessageHeaders.TIMESTAMP, LocalDateTime.now())));
    }

}
