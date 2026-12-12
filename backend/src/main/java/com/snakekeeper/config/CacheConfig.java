package com.snakekeeper.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;
import tools.jackson.databind.jsontype.impl.DefaultTypeResolverBuilder;

import java.time.Duration;

/**
 * Redis 快取設定。
 *
 * <pre>
 * 快取名稱      TTL    說明
 * ----------   -----  ----------------------
 * species      24 h   品種（靜態查閱資料）
 * studios      24 h   工作室（靜態查閱資料）
 * snakes       10 min 蛇隻列表 / 詳情
 * customers    10 min 客戶列表 / 詳情
 * finance       1 h   財務報表（月報 / 年報 / 單蛇損益）
 * </pre>
 *
 * Redis 連線失敗時，由 {@link #errorHandler()} 靜默吞掉錯誤，請求自動 fallback 回 DB。
 */
@Slf4j
@EnableCaching
@Configuration
public class CacheConfig implements CachingConfigurer {

    private static final RedisSerializationContext.SerializationPair<Object> JSON_SERIALIZER;

    static {
        // 反序列化時只允許專案自己的類別與 java.util 集合，避免任意類別被實例化
        PolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder()
                .allowIfSubType("com.snakekeeper.")
                .allowIfSubType("java.util.")
                .build();
        JsonMapper mapper = JsonMapper.builder()
                .configureForJackson2()
                .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                // 只對 DTO / Collection 類別加 @class，排除 Number、String、Boolean、java.time.*
                // 避免 BigDecimal 被包成 ["java.math.BigDecimal", 0.00] 的陣列格式
                .setDefaultTyping(new DefaultTypeResolverBuilder(
                        ptv, DefaultTyping.NON_FINAL,
                        JsonTypeInfo.As.PROPERTY, JsonTypeInfo.Id.CLASS, "@class") {
                    @Override
                    public boolean useForType(JavaType t) {
                        Class<?> raw = t.getRawClass();
                        if (t.isPrimitive()) return false;
                        if (Number.class.isAssignableFrom(raw)) return false;
                        if (raw == String.class || raw == Boolean.class) return false;
                        if (raw.getPackageName().startsWith("java.time")) return false;
                        return super.useForType(t);
                    }
                })
                .build();
        JSON_SERIALIZER = RedisSerializationContext.SerializationPair
                .fromSerializer(new GenericJacksonJsonRedisSerializer(mapper));
    }

    /** 用單冒號取代 Spring 預設的雙冒號，與 Redis 社群慣例一致 */
    private static RedisCacheConfiguration cacheConfig(Duration ttl) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(ttl)
                .computePrefixWith(name -> name + ":")
                .serializeValuesWith(JSON_SERIALIZER);
    }

    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
        return builder -> builder
                .withCacheConfiguration("species",  cacheConfig(Duration.ofHours(24)))
                .withCacheConfiguration("studios",  cacheConfig(Duration.ofHours(24)))
                .withCacheConfiguration("snakes",   cacheConfig(Duration.ofMinutes(10)))
                .withCacheConfiguration("customers", cacheConfig(Duration.ofMinutes(10)))
                .withCacheConfiguration("finance",  cacheConfig(Duration.ofHours(1)));
    }

    /**
     * Redis 出錯時記 warning log，不拋例外，讓請求 fallback 回 DB。
     */
    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException e, Cache cache, Object key) {
                log.warn("[Cache] 讀取失敗，cache={}, key={}，fallback 回 DB", cache.getName(), key, e);
            }

            @Override
            public void handleCachePutError(RuntimeException e, Cache cache, Object key, Object value) {
                log.warn("[Cache] 寫入失敗，cache={}, key={}", cache.getName(), key, e);
            }

            @Override
            public void handleCacheEvictError(RuntimeException e, Cache cache, Object key) {
                log.warn("[Cache] 刪除失敗，cache={}, key={}", cache.getName(), key, e);
            }

            @Override
            public void handleCacheClearError(RuntimeException e, Cache cache) {
                log.warn("[Cache] 清除失敗，cache={}", cache.getName(), e);
            }
        };
    }
}
