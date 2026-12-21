package org.example.service;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.DishDto;
import org.example.entity.Dish;
import org.example.exception.DishNotFoundException;
import org.example.repository.DishRepository;
import org.example.service.stock.StockBackend;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/***
 * 庫存與菜單服務。
 * -讀路徑:菜單快取採cache-aside(TTL 60S)
 * -熱點路徑:庫存透過StockBackend原子扣減(防超賣第一防線)StockBackend依profile切換:
 * -非local:RedisStockBackend(Lua原子扣減)
 * -local: inMemoryStockBackend(免redis，單機驗證)
 */
@Service
public class StockService {
    private static final Duration MENU_TTL= Duration.ofSeconds(60);
    private final DishRepository dishRepository;
    private final StockBackend stockBackend;
    private final ObjectMapper objectMapper;


    public StockService(DishRepository dishRepository,
                        StockBackend stockBackend,
                        ObjectMapper objectMapper){
        this.dishRepository = dishRepository;
        this.stockBackend = stockBackend;
        this.objectMapper = objectMapper;
    }

    /***
     * 取得菜單。先讀快取 未命中則查DB並回填
     */
    public List<DishDto> getMenu(){
        List<DishDto> menu = null;
        String cached = stockBackend.getMenuCache();
        if(cached != null){
            try{
                menu = objectMapper.readValue(cached, new TypeReference<List<DishDto>>() {});
            }catch(Exception ignored){
                //快取損壞則忽略 走DB
            }
        }
        if(menu==null){
            menu = new ArrayList<>();
            for(Dish d:dishRepository.findAll()){
                menu.add(toDto(d));
            }
            try{
                stockBackend.setMenuCache(objectMapper.writeValueAsString(menu),MENU_TTL);
            }catch(Exception ignored){

            }
        }
        //以即時庫存覆寫availableStock(快取僅用於菜色基本資料)
        for(DishDto dto:menu){
            Long stock = getStock(dto.getId());
            if(stock!=null){
                dto.setAvailableStock(stock.intValue());
            }
        }
        return menu;
    }
    public DishDto getDish(Long dishId){
        Dish dish = dishRepository.findById(dishId).
                orElseThrow(() ->new DishNotFoundException("找不到菜色id=" + dishId));
        Long stock = getStock(dishId);
        DishDto dto = toDto(dish);
        if(stock!= null){
            dto.setAvailableStock(stock.intValue());
        }
        return dto;
    }

    /*
        原子扣減庫存(防超賣第一層防線)
        return: >=0 扣減後剩餘庫存; -1 庫存不夠; -2庫存key不存在
     */
    public long tryDeductFromRedis(Long dishId,int qty){
        return stockBackend.tryDeduct(dishId,qty);
    }

    public void restoreToRedis(Long dishId,int qty){stockBackend.restore(dishId,qty);}

    /**
     *
     */
    public Long getStock(Long dishId){
        Long stock = stockBackend.getStock(dishId);
        if(stock == null){
            Dish dish = dishRepository.findById(dishId).orElse(null);
            if(dish!=null&&dish.getAvailableStock()!=null){
                stockBackend.setStock(dishId,dish.getAvailableStock());
                return dish.getAvailableStock().longValue();
            }
        }
        return stock;
    }

    /*
        取得所有菜色的即時庫存(供指標匯總)
     */
    public Map<Long,Long> getAllStock(){
        Map<Long,Long> map = new HashMap<>();
        for(Dish d:dishRepository.findAll()){
            Long s = getStock(d.getId());
            map.put(d.getId(),s ==null? 0 : s);
        }
        return map;
    }

    /*
     將DB庫存載入(或重設)至庫存後端並清除菜單快取
     */
    public void warmStockToRedis(Long dishId,int stock){
        stockBackend.setStock(dishId,stock);
        evictMenuCache();
    }
    public void evictMenuCache(){stockBackend.evictMenuCache();}

    private DishDto toDto(Dish d){
        return DishDto.builder()
                .id(d.getId())
                .name(d.getName())
                .description(d.getDescription())
                .price(d.getPrice())
                .totalStock(d.getTotalStock())
                .availableStock(d.getAvailableStock())
                .build();
    }


}
