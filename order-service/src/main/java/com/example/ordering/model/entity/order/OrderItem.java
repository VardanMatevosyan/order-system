package com.example.ordering.model.entity.order;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.id.uuid.UuidValueGenerator;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@ToString()
@Table(name = "order_items",  schema = "orders", indexes = {
        @Index(name = "idx_order_id", columnList = "order_id")
})
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @UuidGenerator(style = UuidGenerator.Style.TIME)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "UUID DEFAULT uuidv7()")
    UUID id;

    @Column(name = "product_id", nullable = false, updatable = false)
    UUID productId;

    @Column(name = "order_id", nullable = false, updatable = false)
    UUID orderId;

    @Column(nullable = false)
    Integer quantity;

    @Column(nullable = false, precision = 19, scale = 2)
    BigDecimal price;

    public BigDecimal getTotalPrice() {
        return price.multiply(new BigDecimal(quantity));
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem orderItem = (OrderItem) o;
        return Objects.equals(id, orderItem.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
