package org.example.entity;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/***
 * 菜色實體
 * availableStock為即時庫存，version欄位用於JPA樂觀鎖(防超賣第二層防線)
 */

@Entity
@Table(name="dish")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Dish {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(nullable = false,precision = 10,scale = 2)
    private BigDecimal price;

    //初始總庫存
    @Column(nullable = false,name = "total_stock")
    private Integer totalStock;

    //即時可用庫存
    @Column(nullable = false,name = "available_stock")
    private Integer availableStock;

    //樂觀鎖版本號
    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "create_at",nullable=false)
    private LocalDateTime createdAt;
}
