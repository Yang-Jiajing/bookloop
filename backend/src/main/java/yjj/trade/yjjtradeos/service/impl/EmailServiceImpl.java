package yjj.trade.yjjtradeos.service.impl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import yjj.trade.yjjtradeos.service.EmailCodeService;
import yjj.trade.yjjtradeos.service.EmailService;

/**
 * 邮件服务实现类
 */
@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private EmailCodeService emailCodeService;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public boolean sendVerificationCode(String toEmail, String code, String type) {
        try {
            // 创建邮件消息
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("【看书来校园二手书】邮箱验证码");
            message.setText("您好！\n\n您的验证码是：" + code + "\n\n该验证码5分钟内有效，请尽快完成验证。\n\n如果是您本人操作，请忽略此邮件。\n\n【看书来校园二手书】");
            // 发送邮件
            javaMailSender.send(message);

            // 将验证码存储到MySQL中
            emailCodeService.saveCode(toEmail, code, type);

            log.info("验证码邮件发送成功，邮箱：{}，类型：{}", toEmail, type);
            return true;
        } catch (Exception e) {
            log.error("验证码邮件发送失败，邮箱：{}，类型：{}，错误：{}", toEmail, type, e.getMessage());
            return false;
        }
    }

    @Override
    public boolean verifyCode(String email, String code, String type) {
        try {
            // 验证验证码
            boolean isValid = emailCodeService.verifyCode(email, code, type);

            if (isValid) {
                // 验证成功后标记为已使用
                emailCodeService.markAsUsed(email, code, type);
                log.info("验证码验证成功，邮箱：{}，类型：{}", email, type);
            } else {
                log.warn("验证码验证失败，邮箱：{}，类型：{}", email, type);
            }

            return isValid;
        } catch (Exception e) {
            log.error("验证码验证失败，邮箱：{}，类型：{}，错误：{}", email, type, e.getMessage());
            return false;
        }
    }
}
