package com.example.ordering.config.state_machine;

import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.state_machine.action.compensation.InventoryCompensationAction;
import com.example.ordering.state_machine.action.compensation.OrderCancelledCompensationAction;
import com.example.ordering.state_machine.action.compensation.PaymentCompensationAction;
import com.example.ordering.state_machine.action.process.*;
import com.example.ordering.state_machine.guard.PaymentProcessGuard;
import com.example.ordering.state_machine.guard.ProductsReservationCheckGuard;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.persist.StateMachineRuntimePersister;

import java.util.EnumSet;

@EnableStateMachineFactory
@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class StateMachineConfig extends EnumStateMachineConfigurerAdapter<OrderingState, OrderingEvent> {

    CreateOrderAction createOrderAction;
    ReserveProductsAction reserveProductsAction;
    ProcessPaymentAction processPaymentAction;
    ShippingAction shippingAction;
    OrderCompleteAction orderCompleteAction;
    PaymentCompensationAction paymentCompensationAction;
    InventoryCompensationAction inventoryCompensationAction;
    OrderCancelledCompensationAction orderCancelledCompensationAction;
    ProductsReservationCheckGuard productsReservationCheckGuard;
    PaymentProcessGuard paymentProcessGuard;
    StateMachineRuntimePersister<OrderingState, OrderingEvent, String> stateMachineRuntimePersister;


    @Override
    public void configure(StateMachineConfigurationConfigurer<OrderingState, OrderingEvent> config) throws Exception {
        config
                .withConfiguration()
                .autoStartup(false)

                .and()

                .withPersistence()
                .runtimePersister(stateMachineRuntimePersister);
    }

    @Override
    public void configure(StateMachineStateConfigurer<OrderingState, OrderingEvent> states) throws Exception {
        states
                .withStates()
                .states(EnumSet.allOf(OrderingState.class))
                .initial(OrderingState.PENDING)
                .end(OrderingState.ORDER_COMPLETED)
                .end(OrderingState.ORDER_CANCELLED);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<OrderingState, OrderingEvent> transitions) throws Exception {
        transitions
                .withExternal()
                .source(OrderingState.PENDING)
                .target(OrderingState.INVENTORY_PROCESSING)
                .event(OrderingEvent.INVENTORY_RESERVE)
                .action(createOrderAction)
                .action(reserveProductsAction)
                .guard(productsReservationCheckGuard)
                .and()

                .withExternal()
                .source(OrderingState.INVENTORY_PROCESSING)
                .target(OrderingState.INVENTORY_RESERVED)
                .event(OrderingEvent.INVENTORY_PROCESSED)
                .action(processPaymentAction)
                .guard(paymentProcessGuard)
                .and()

                .withExternal()
                .source(OrderingState.INVENTORY_RESERVED)
                .target(OrderingState.PAYMENT_COMPLETED)
                .event(OrderingEvent.PAYMENT_PROCESSED)
                .action(shippingAction)
                .and()

                .withExternal()
                .source(OrderingState.PAYMENT_COMPLETED)
                .target(OrderingState.ORDER_COMPLETED)
                .event(OrderingEvent.SHIPPING_PROCESSED)
                .action(orderCompleteAction)
                .and()


                // Compensation
                .withExternal()
                .source(OrderingState.PENDING)
                .target(OrderingState.ORDER_CANCELLED)
                .event(OrderingEvent.ORDER_CREATION_FAILED)
                .action(orderCancelledCompensationAction)
                .and()

                .withExternal()
                .source(OrderingState.INVENTORY_PROCESSING)
                .target(OrderingState.ORDER_CANCELLED)
                .event(OrderingEvent.INVENTORY_FAILED)
                .action(orderCancelledCompensationAction)
                .and()

                .withExternal()
                .source(OrderingState.PAYMENT_COMPLETED)
                .target(OrderingState.PAYMENT_COMPENSATING)
                .event(OrderingEvent.SHIPPING_FAILED)
                .action(paymentCompensationAction)
                .and()

                .withExternal()
                .source(OrderingState.PAYMENT_COMPENSATING)
                .target(OrderingState.PAYMENT_COMPENSATED)
                .event(OrderingEvent.PAYMENT_COMPENSATED)
                .action(inventoryCompensationAction)
                .and()

                .withExternal()
                .source(OrderingState.INVENTORY_RESERVED)
                .target(OrderingState.INVENTORY_COMPENSATING)
                .event(OrderingEvent.PAYMENT_FAILED)
                .action(inventoryCompensationAction)
                .and()

                .withExternal()
                .source(OrderingState.INVENTORY_COMPENSATING)
                .target(OrderingState.ORDER_CANCELLED)
                .event(OrderingEvent.INVENTORY_COMPENSATED)
                .event(OrderingEvent.PAYMENT_COMPENSATED)
                .action(orderCancelledCompensationAction);

    }

}
