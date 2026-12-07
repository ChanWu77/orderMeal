package org.example.service;

import org.example.dto.PlaceOrderRequest;
import org.example.dto.PlaceOrderResponse;
import org.example.entity.Order;
import org.example.exception.SoldOutException;
import org.example.repository.OrderRepository;
import org.springframework.stereotype.Service;

/***
 * 訂單核心服務
 * 防超賣兩層防線:1)Redis Lua園子扣減:擋掉節大多數併發，避免打報資料庫
 * 2)MySQL原子更新UPDATE 資料庫層最終保證，若受影響列數為0，回補REDIS並拋出SoldOutException
 */
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderPersistenceService orderPersistenceService;
    private final StockService stockService;
    private final MetricsService metricsService;
    public OrderService(OrderRepository orderRepository, OrderPersistenceService orderPersistenceService,
                        StockService stockService,MetricsService metricsService) {
        this.orderRepository = orderRepository;
        this.orderPersistenceService = orderPersistenceService;
        this.stockService = stockService;
        this.metricsService = metricsService;
    }

    public PlaceOrderResponse placeOrder(PlaceOrderRequest request){
        long start = System.nanoTime();
        Long dishId = request.getDishId();
        int quantity = request.getQuantity();

        //第一層防線:Redis原子扣減庫存
        long redisResult = stockService.tryDeductFromRedis(dishId, quantity);
        if(redisResult == -1){
            metricsService.recordSoldOut(System.nanoTime() - start);
            throw new RuntimeException("庫存不足(Redis)");
        }else if(redisResult == -2) {
            metricsService.recordSoldOut(System.nanoTime() - start);
            throw new RuntimeException("庫存尚未初始化，請先呼叫/api/admin/reset");
        }

        //第二層防線:DB原子扣減 + 寫入訂單
        try{
            PlaceOrderResponse response = orderPersistenceService.persistOrder(request);
            metricsService.recordSuccess(System.nanoTime() - start);
            return response;
        }catch(SoldOutException e){
            //DB層判斷無庫存(理論上與Redis不一致才會發生):回補redis，記為超賣風險事件
            stockService.restoreToRedis(dishId, quantity);
            metricsService.recordOversell();
            metricsService.recordSoldOut(System.nanoTime() - start);
            throw new RuntimeException("庫存不足(DB)");
        }catch(RuntimeException e){
            //其他錯誤:回補redis，避免庫存洩漏
            stockService.restoreToRedis(dishId, quantity);
            metricsService.recordError();
            throw new RuntimeException("訂單處理失敗");
        }
    }

    public Order getOrder(Long orderId){
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("找不到訂單id=" + orderId));
    }

}
