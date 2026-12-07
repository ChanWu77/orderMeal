package org.example.service.stock;

import java.time.Duration;

/***
 * 庫存後端抽象。
 * -正式/docker環境:RedisStockBackend(Lua原子扣減 + 分散式快取)
 * -local環境:InMemoryStockBackend(免Redis 單機驗證使用)
 */

public interface StockBackend {
    /*
     原子扣減庫存
     >=0 扣減後剩餘庫存; -1 庫存不足 ; -2庫存尚未初始化
     */
    long tryDeduct(Long dishId,int qty);

    /*
     回補庫存(DB樂觀鎖失敗的時候使用)
     */
    void restore(Long dishId,int qty);
    /*
      取得即時庫存;不存在回傳NULL
     */
    Long getStock(Long dishId);
    void setStock(Long dishId,int stock);

    /*
     取得菜單快取JSON,未命中回傳NULL
     */
    String getMenuCache();
    void setMenuCache(String json, Duration ttl);

    /*
     刪除菜單快取
     */
    void evictMenuCache();


}
