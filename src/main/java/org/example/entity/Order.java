package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/***
 * 訂單實體
 */
@Entity
@Table(name="orders",indexes = {
        @Index(name="idx_orders_user_created",columnList = "user_id,created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false,length = 64)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length=20)
    private OrderStatus status;

    @Column(name = "total_amount",nullable = false,precision = 12,scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "created_at",nullable = false)
    private LocalDateTime createdAt;

    @Builder.Default
    @OneToMany(mappedBy = "order",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    public enum OrderStatus{
        CREATED,FAILED,CANCELLED
    }

}
