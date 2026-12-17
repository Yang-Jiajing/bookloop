package yjj.trade.yjjtradeos.service;
/**
 * 邮件服务接口
 */
public interface EmailService {

    /**
     * 发送验证码邮件
     *
     * @param toEmail 接收邮箱
     * @param code    验证码
     * @param type    类型（REGISTER-注册，LOGIN-登录）
     * @return 是否发送成功
     */
    boolean sendVerificationCode(String toEmail, String code, String type);

    /**
     * 验证验证码是否正确
     *
     * @param email 邮箱
     * @param code  验证码
     * @param type  类型（REGISTER-注册，LOGIN-登录）
     * @return 是否正确
     */
    boolean verifyCode(String email, String code, String type);
}
