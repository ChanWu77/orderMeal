package org.example.entity;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;

/***
 * 訂單明細實體表
 */

@Entity
@Table(name = "order_item",indexes = {
        @Index(name = "idx_order_item_order",columnList = "order_id"),
        @Index(name = "idx_order_item_dish",columnList = "dish_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name="order_id",nullable = false)
    private Order order;

    @Column(name="dish_id",nullable = false)
    private Long dishId;

    @Column(name="dish_name",nullable = false,length=100)
    private String dishName;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name="unit_price",nullable = false,precision = 10,scale=2)
    private BigDecimal unitPrice;
}
