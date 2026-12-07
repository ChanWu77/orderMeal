package org.example.repository;

import io.lettuce.core.dynamic.annotation.Param;
import org.example.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/***
 * 訂單資料存取層
 */
public interface OrderRepository extends JpaRepository<Order,Long> {
    /***
     * 統計某菜色"成功"的訂單總數量(用於超賣驗證)
     */
    @Query("SELECT COALESCE(SUM(i.quantity),0)FROM OrderItem i " +
    "WHERE i.dishId = :dishId AND i.order.status = org.example.entity.Order$OrderStatus.CREATED")
    long sumSuccessfulQantityByDish(@Param("dishId")Long dishId);
}
