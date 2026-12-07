package org.example.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;

/***
 * Redis相關設定
 * -共用:ObjectMapper(JSON序列化)-僅非local profile:載入Lua原子扣減腳本(防超賣第一層防線)
 * local profile使用InMemoryStockBackend，不需Redis/Lua。
 * 注意:StringRedisTemplate直接使用Spring Boot自動配置的bean，不自訂以免bean名稱衝突
 */

@Configuration
public class RedisConfig {

    @Bean
    public ObjectMapper objectMapper(){
        return new ObjectMapper();
    }

    /***
     * Lua扣減腳本。回傳值: >= 0 扣減成功後的剩餘庫存-1庫存不足-2key不存在(庫存尚未初始化)
     */
    @Bean
    @Profile("!local")
    public DefaultRedisScript<Long> defaultRedisScript(){
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/deduct_stock.lua")));
        script.setResultType(long.class);
        return script;
    }

}
