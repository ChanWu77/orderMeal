package org.example.service;

import org.example.dto.CreateDishRequest;
import org.example.dto.VerifyResponse;
import org.example.entity.Dish;
import org.example.exception.DishNotFoundException;
import org.example.repository.DishRepository;
import org.example.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AdminService {

    private final StockService stockService;
    private final DishRepository dishRepository;
    private final OrderRepository orderRepository;

    public AdminService(StockService stockService, DishRepository dishRepository, OrderRepository orderRepository) {
        this.stockService = stockService;
        this.dishRepository = dishRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Dish createDish(CreateDishRequest request) {
        Dish dish = Dish.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .totalStock(request.getStock())
                .availableStock(request.getStock())
                .createdAt(LocalDateTime.now())
                .build();

        Dish saved =  dishRepository.save(dish);
        stockService.warmStockToRedis(saved.getId(), saved.getAvailableStock());
        return saved;
    }

    /***
     * 重設庫存(壓測前使用):同時更新DB庫存、Redis庫存、清除菜單快取
     */
    @Transactional
    public Dish resetStock(Long dishId,int stock) {
        int affected = dishRepository.resetStock(dishId, stock);
        if(affected == 0) {
            throw new DishNotFoundException("找不到菜色id=" + dishId);
        }
        stockService.warmStockToRedis(dishId, stock);
        return dishRepository.findById(dishId)
                .orElseThrow(()-> new DishNotFoundException("找不到菜色id=" + dishId));
    }

    /***
     * 超賣驗證:比對初始庫存與成功訂單總數量
     */
    public VerifyResponse verify(Long dishId){
        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new DishNotFoundException("找不到菜色id=" + dishId));
        long successQty = orderRepository.sumSuccessfulQantityByDish(dishId);
        int initialStock = dish.getTotalStock();
        boolean oversell = successQty > initialStock;
        String message = oversell ? "偵測到超賣!成功訂單量"+ successQty+">初始庫存"+initialStock
                : "無超賣。成功訂單量"+ successQty+"<=初始庫存"+initialStock;

        return VerifyResponse.builder()
                .dishId(dishId)
                .dishName(dish.getName())
                .initialStock(initialStock)
                .availableStock(dish.getAvailableStock())
                .successfulQuantity(successQty)
                .oversell(oversell)
                .message(message)
                .build();

    }

}
