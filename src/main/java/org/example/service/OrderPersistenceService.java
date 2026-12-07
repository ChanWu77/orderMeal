package org.example.service;

import org.example.dto.PlaceOrderRequest;
import org.example.dto.PlaceOrderResponse;
import org.example.entity.Dish;
import org.example.entity.Order;
import org.example.entity.OrderItem;
import org.example.exception.SoldOutException;
import org.example.repository.DishRepository;
import org.example.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

@Service
public class OrderPersistenceService {
    private final DishRepository dishRepository;
    private final OrderRepository orderRepository;
    public OrderPersistenceService(DishRepository dishRepository, OrderRepository orderRepository) {
        this.dishRepository = dishRepository;
        this.orderRepository = orderRepository;
    }

    /***
     * 於單一交易內:資料庫原子扣減庫存 + 寫入訂單與明細。
     * UPDATE ...WHERE available_stock >= qty 作為資料庫層級最終防線
     */
    @Transactional
    public PlaceOrderResponse persistOrder(PlaceOrderRequest request){
        Long dishId = request.getDishId();
        int quantity = request.getQuantity();
        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new RuntimeException("找不到菜色id=" + dishId));
        int affected = dishRepository.deductStock(dishId, quantity);
        if(affected == 0){
            throw new SoldOutException("庫存不足(DB)");
        }

        BigDecimal unitPrice = dish.getPrice();
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(quantity));

        Order order = Order.builder()
                .userId(request.getUserId())
                .status(Order.OrderStatus.CREATED)
                .totalAmount(total)
                .createdAt(LocalDateTime.now())
                .build();
        OrderItem item = OrderItem.builder()
                .dishId(dishId)
                .dishName(dish.getName())
                .quantity(quantity)
                .unitPrice(unitPrice)
                .order(order)
                .build();
        order.setItems(Collections.singletonList(item));
        Order saved = orderRepository.save(order);
        return PlaceOrderResponse.builder()
                .orderId(saved.getId())
                .status(saved.getStatus().name())
                .remainingStock(null)
                .build();
    }

}
