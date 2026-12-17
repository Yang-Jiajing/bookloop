package yjj.trade.yjjtradeos.controller;
import cn.hutool.core.util.RandomUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.service.EmailService;

/**
 * 邮件控制器
 */
@Api(tags = "邮件管理")
@RestController
@RequestMapping("/email")
@CrossOrigin
public class EmailController {

    @Autowired
    private EmailService emailService;

    @ApiOperation("发送验证码邮件")
    @PostMapping("/send-code")
    public Result<?> sendCode(@RequestBody EmailRequest request) {
        String email = request.getEmail();
        String type = request.getType();

        // 验证邮箱格式
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            return Result.error("邮箱格式不正确");
        }

        // 生成6位随机数字验证码
        String code = RandomUtil.randomNumbers(6);

        // 发送验证码邮件
        boolean success = emailService.sendVerificationCode(email, code, type);

        if (success) {
            return Result.success("验证码发送成功，请查收邮件");
        } else {
            return Result.error("验证码发送失败，请稍后重试");
        }
    }

    @ApiOperation("验证验证码")
    @PostMapping("/verify-code")
    public Result<?> verifyCode(@RequestBody EmailVerifyRequest request) {
        boolean success = emailService.verifyCode(request.getEmail(), request.getCode(), request.getType());

        if (success) {
            return Result.success("验证码正确");
        } else {
            return Result.error("验证码错误或已过期");
        }
    }

    @Data
    public static class EmailRequest {
        private String email;
        private String type;
    }

    @Data
    public static class EmailVerifyRequest {
        private String email;
        private String code;
        private String type;
    }
}
