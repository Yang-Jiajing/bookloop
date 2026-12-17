package yjj.trade.yjjtradeos.service.impl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import yjj.trade.yjjtradeos.service.TokenService;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Token 服务实现类
 * 使用 Redis 存储登录 Token
 */
@Slf4j
@Service
public class TokenServiceImpl implements TokenService {

    /**
     * Token 存储的 Key 前缀
     * 格式: token:{token值} -> userId
     * 格式: user:tokens:{userId} -> Set<token值>
     */
    private static final String TOKEN_KEY_PREFIX = "token:";
    private static final String USER_TOKENS_PREFIX = "user:tokens:";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void saveToken(String token, Long userId, long expireTime) {
        try {
            // 1. 删除该用户的所有旧 Token（实现单点登录）
            deleteUserTokens(userId);

            // 2. 保存 token -> userId 的映射
            String tokenKey = TOKEN_KEY_PREFIX + token;
            redisTemplate.opsForValue().set(tokenKey, userId, expireTime, TimeUnit.SECONDS);
            log.info("Token 已保存到 Redis - token: {}, userId: {}, expireTime: {}s", 
                    token.substring(0, Math.min(20, token.length())) + "...", userId, expireTime);

            // 3. 保存 userId -> token 的反向映射（用于删除用户所有 Token）
            String userTokensKey = USER_TOKENS_PREFIX + userId;
            redisTemplate.opsForSet().add(userTokensKey, token);
            redisTemplate.expire(userTokensKey, expireTime, TimeUnit.SECONDS);

        } catch (Exception e) {
            log.error("保存 Token 到 Redis 失败 - token: {}, userId: {}", token, userId, e);
            throw new RuntimeException("Token 保存失败", e);
        }
    }

    @Override
    public Long getUserIdByToken(String token) {
        try {
            String tokenKey = TOKEN_KEY_PREFIX + token;
            Object userId = redisTemplate.opsForValue().get(tokenKey);
            if (userId != null) {
                return Long.parseLong(userId.toString());
            }
            return null;
        } catch (Exception e) {
            log.error("从 Redis 获取 Token 对应用户 ID 失败 - token: {}", token, e);
            return null;
        }
    }

    @Override
    public void deleteToken(String token) {
        try {
            // 1. 获取 userId
            Long userId = getUserIdByToken(token);
            if (userId != null) {
                // 2. 从用户 Token 集合中删除
                String userTokensKey = USER_TOKENS_PREFIX + userId;
                redisTemplate.opsForSet().remove(userTokensKey, token);
            }

            // 3. 删除 Token
            String tokenKey = TOKEN_KEY_PREFIX + token;
            redisTemplate.delete(tokenKey);
            log.info("Token 已从 Redis 删除 - token: {}", token.substring(0, Math.min(20, token.length())) + "...");

        } catch (Exception e) {
            log.error("从 Redis 删除 Token 失败 - token: {}", token, e);
        }
    }

    @Override
    public boolean validateToken(String token) {
        try {
            String tokenKey = TOKEN_KEY_PREFIX + token;
            return Boolean.TRUE.equals(redisTemplate.hasKey(tokenKey));
        } catch (Exception e) {
            log.error("验证 Token 失败 - token: {}", token, e);
            return false;
        }
    }

    @Override
    public void deleteUserTokens(Long userId) {
        try {
            String userTokensKey = USER_TOKENS_PREFIX + userId;
            Set<Object> tokens = redisTemplate.opsForSet().members(userTokensKey);
            
            if (tokens != null && !tokens.isEmpty()) {
                for (Object tokenObj : tokens) {
                    String token = tokenObj.toString();
                    String tokenKey = TOKEN_KEY_PREFIX + token;
                    redisTemplate.delete(tokenKey);
                }
                redisTemplate.delete(userTokensKey);
                log.info("已删除用户的所有 Token - userId: {}, count: {}", userId, tokens.size());
            }
        } catch (Exception e) {
            log.error("删除用户所有 Token 失败 - userId: {}", userId, e);
        }
    }
}
