package org.example.dulypaiddemo.config;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

//@Configuration
//@EnableCaching
public class CacheConfig {

//    @Bean
//    public CacheManager cacheManager(RedisConnectionFactory cf) {
//        // Modern, safe polymorphic typing
//        var ptv = BasicPolymorphicTypeValidator.builder()
//                .allowIfSubType(Object.class)   // adjust to your domain for tighter security
//                .build();
//
//        ObjectMapper om = JsonMapper.builder()
//                .activateDefaultTyping(ptv, ObjectMapper.DefaultTyping.NON_FINAL)
//                .build();
//
//        var valueSerializer = new GenericJackson2JsonRedisSerializer(om);
//        var keySerializer = new StringRedisSerializer();
//
//        var cfg = RedisCacheConfiguration.defaultCacheConfig()
//                .entryTtl(Duration.ofHours(1))
//                .enableTimeToIdle()  // sliding expiration, if you're on Spring Data 3.2+
//                .disableCachingNullValues()
//                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(keySerializer))
//                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(valueSerializer));
//
//        return RedisCacheManager.builder(cf).cacheDefaults(cfg).build();
//    }
}