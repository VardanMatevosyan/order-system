package com.example.ordering.state_machine.guard;

import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.model.dto.ProductDto;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.guard.Guard;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static java.util.Objects.nonNull;


@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class ProductsReservationCheckGuard implements Guard<OrderingState, OrderingEvent> {

    @Override
    public boolean evaluate(StateContext<OrderingState, OrderingEvent> context) {
        Map<Object, Object> variables = context.getExtendedState().getVariables();
        List<ProductDto> reservedProducts = (List<ProductDto>) variables.get("products");
        return nonNull(reservedProducts) && !reservedProducts.isEmpty();
    }
}
