package com.example.ordering.service.state_machine.event.impl.process;

import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.model.event.constant.ReplyEventResultState;
import com.example.ordering.model.event.inventory.reply.InventoryOrderProductReserveReplyEvent;
import com.example.ordering.service.common.OrderService;
import com.example.ordering.service.state_machine.event.EventStateMachineService;
import com.example.ordering.service.state_machine.AbstractStateMachineService;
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
@Qualifier("inventoryReserveReplyStateMachineServiceImpl")
@Slf4j
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class InventoryOrderReserveReplyStateMachineServiceImpl
        extends AbstractStateMachineService<OrderingState, OrderingEvent, String> 
        implements EventStateMachineService<InventoryOrderProductReserveReplyEvent> {

    OrderService orderService;

    public InventoryOrderReserveReplyStateMachineServiceImpl(
            StateMachineFactory<OrderingState, OrderingEvent> stateMachineFactory,
            StateMachinePersister<OrderingState, OrderingEvent, String> persister,
            StateMachinePersist<OrderingState, OrderingEvent, String> stateMachinePersist,
            OrderService orderService) {
        super(stateMachineFactory, persister, stateMachinePersist);
        this.orderService = orderService;
    }

    @Override
    public void processEvent(InventoryOrderProductReserveReplyEvent event) {
        var orderId = event.getOrderId();
        var message = buildSagaEvent(event);
        var variables = getVariables(event);

        // TODO update order total prise here or on state changed listener. Impl when inventory service will be ready
        //         // I can't relate on data that comes from user request
        //        // I need to retrieve the products price from product service OR do the calculation on payment service side
        //        // when reserving the products for the order
        //        // and return the total price in the inventory reply dto object that I can get in the consumer on the order service side
        //        // after I can update  the order and set the total prise

        handleEvent(orderId, message, variables);
        orderService.updateTotalPrice(orderId, event.getTotalPrice());

        log.info("Send event to state machine with event {}", message.getPayload());
    }


    private Message<OrderingEvent> buildSagaEvent(InventoryOrderProductReserveReplyEvent eventRecord) {
        var productsReservationState = eventRecord.getReplyEventResultState();
        var smEvent = getSmEvent(productsReservationState);
        return buildReserveInventoryMessage(smEvent);
    }

    private Map<String, Object> getVariables(InventoryOrderProductReserveReplyEvent event) {
        return Map.of(
                "totalPrise", event.getTotalPrice()
        );
    }

    private OrderingEvent getSmEvent(ReplyEventResultState productsReservationState) {
        return productsReservationState.equals(SUCCESS)
                ? OrderingEvent.INVENTORY_PROCESSED
                : OrderingEvent.INVENTORY_FAILED;
    }

    private Message<OrderingEvent> buildReserveInventoryMessage(OrderingEvent event) {
        return MessageBuilder.createMessage(
                event,
                new MessageHeaders(Map.of(MessageHeaders.TIMESTAMP, LocalDateTime.now())));
    }


}
