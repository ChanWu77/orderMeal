package org.example.config;

import org.example.entity.Dish;
import org.example.repository.DishRepository;
import org.example.service.StockService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DishRepository dishPepository;
    private final StockService stockService;

    public DataSeeder(DishRepository dishRepository,StockService stockService){
        this.dishPepository = dishRepository;
        this.stockService = stockService;
    }

    @Override
    public void run(String... args){
        if(dishPepository.count() > 0){
            //已有資料，仍確保redis庫存同步
            dishPepository.findAll().forEach(dish -> {
                stockService.restoreToRedis(dish.getId(), dish.getAvailableStock());
            });
        }
        seed("排骨便當","招牌酥炸排骨 + 三樣配菜", new BigDecimal("90.00"),500);
        seed("雞腿便當","多汁滷雞腿 + 三樣配菜", new BigDecimal("95.00"),500);
        seed("素食便當","當季食蔬 + 板豆腐", new BigDecimal("80.00"),300);
        seed("牛肉麵","紅燒牛肉麵) + 小菜", new BigDecimal("120.00"),200);
    }

    private void seed(String name, String desc, BigDecimal price, int stock){
        Dish dish = Dish.builder()
                .name(name)
                .description(desc)
                .price(price)
                .totalStock(stock)
                .availableStock(stock)
                .createdAt(LocalDateTime.now())
                .build();
        Dish dishSaved = dishPepository.save(dish);
        stockService.warmStockToRedis(dishSaved.getId(), stock);
    }
}
