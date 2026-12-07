package org.example.service.stock;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collections;

/***
 * Redis庫存後端(正式環境)透過Lua腳本原子扣減庫存，作為防超賣第一層防線
 */
@Component
@Profile("!local")
public class RedisStockBackend implements StockBackend{
    private static final String STOCK_KEY_PREFIX="stock";
    private static final String MENU_CACHE_KEY="menu:all";

    private final StringRedisTemplate redis;
    private final DefaultRedisScript<Long> deductStockScript;

    public RedisStockBackend(StringRedisTemplate redis, DefaultRedisScript<Long> deductStockScript) {
        this.redis = redis;
        this.deductStockScript = deductStockScript;
    }

    private static String stockKey(Long dishId){return STOCK_KEY_PREFIX+dishId;}

    @Override
    public long tryDeduct(Long dishId, int qty) {
        Long result = redis.execute(
                deductStockScript,
                Collections.singletonList(stockKey(dishId)),
                String.valueOf(qty));
            return result==null?-2:result;

    }

    @Override
    public void restore(Long dishId, int qty) {
        redis.opsForValue().increment(stockKey(dishId),qty);
    }

    @Override
    public Long getStock(Long dishId) {
        String v = redis.opsForValue().get(stockKey(dishId));
        return v == null?null:Long.parseLong(v);
    }

    @Override
    public void setStock(Long dishId, int stock) {
        redis.opsForValue().set(stockKey(dishId),String.valueOf(stock));
    }

    @Override
    public String getMenuCache() {
        return redis.opsForValue().get(MENU_CACHE_KEY);
    }

    @Override
    public void setMenuCache(String json, Duration ttl) {
        redis.opsForValue().set(MENU_CACHE_KEY,json,ttl);
    }

    @Override
    public void evictMenuCache() {
        redis.delete(MENU_CACHE_KEY);
    }
}
