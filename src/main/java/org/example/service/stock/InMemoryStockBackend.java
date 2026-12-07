package org.example.service.stock;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryStockBackend implements StockBackend {

    private final ConcurrentHashMap<Long, AtomicLong> stocks = new ConcurrentHashMap<>();

    private volatile String menuCacheJson;
    private volatile long menuCacheExpireTime;

    @Override
    public long tryDeduct(Long dishId, int qty) {
        AtomicLong stock = stocks.get(dishId);
        if(stock==null){
            return -2;//尚未初始化
        }
        //CAS迴圈:原子check-and-decremennt避免超賣
        while(true){
            long current = stock.get();
            if(current<qty){
                return -1;//庫存不足
            }
            long newStock = current - qty;
            if(stock.compareAndSet(current,newStock)){
                return newStock;
            }
        }
        //CAS失敗代表其他線程已經修改庫存,重新嘗試
    }

    @Override
    public void restore(Long dishId, int qty) {
        stocks.computeIfAbsent(dishId,k->new AtomicLong(0)).addAndGet(qty);

    }

    @Override
    public Long getStock(Long dishId) {
        AtomicLong stock = stocks.get(dishId);
        return stock != null ? stock.get() : null;
    }

    @Override
    public void setStock(Long dishId, int stock) {


    }



    @Override
    public String getMenuCache() {
        return null;
    }

    @Override
    public void setMenuCache(String json, java.time.Duration ttl) {

    }

    @Override
    public void evictMenuCache() {

    }
}
