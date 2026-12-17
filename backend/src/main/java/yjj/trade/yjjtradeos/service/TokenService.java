package yjj.trade.yjjtradeos.service;
/**
 * Token 服务接口
 * 用于管理 Redis 中的登录 Token
 */
public interface TokenService {

    /**
     * 保存 Token 到 Redis
     *
     * @param token  登录 token
     * @param userId 用户 ID
     * @param expireTime 过期时间（秒）
     */
    void saveToken(String token, Long userId, long expireTime);

    /**
     * 获取 Token 对应的用户 ID
     *
     * @param token 登录 token
     * @return 用户 ID，不存在返回 null
     */
    Long getUserIdByToken(String token);

    /**
     * 删除 Token
     *
     * @param token 登录 token
     */
    void deleteToken(String token);

    /**
     * 验证 Token 是否有效
     *
     * @param token 登录 token
     * @return 是否有效
     */
    boolean validateToken(String token);

    /**
     * 删除用户的所有 Token（用于单点登录踢出旧设备）
     *
     * @param userId 用户 ID
     */
    void deleteUserTokens(Long userId);
}
