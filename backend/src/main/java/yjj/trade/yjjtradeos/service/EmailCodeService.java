package yjj.trade.yjjtradeos.service;
/**
 * 邮箱验证码服务接口
 */
public interface EmailCodeService {

    /**
     * 保存验证码
     *
     * @param email 邮箱地址
     * @param code  验证码
     * @param type  类型（REGISTER-注册，LOGIN-登录）
     */
    void saveCode(String email, String code, String type);

    /**
     * 验证验证码
     *
     * @param email 邮箱地址
     * @param code  验证码
     * @param type  类型（REGISTER-注册，LOGIN-登录）
     * @return 验证是否成功
     */
    boolean verifyCode(String email, String code, String type);

    /**
     * 标记验证码为已使用
     *
     * @param email 邮箱地址
     * @param code  验证码
     * @param type  类型
     */
    void markAsUsed(String email, String code, String type);

    /**
     * 清理过期验证码
     */
    void cleanExpiredCodes();
}
