package org.example.repository;

import org.example.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

/***
 * 訂單明細資料存取層
 */

public interface OrderItemRepository extends JpaRepository<OrderItem,Long> {

}
