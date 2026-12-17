package yjj.trade.yjjtradeos.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 修改邮箱 DTO
 */
@Data
public class ChangeEmailDTO {

    /**
     * 新邮箱地址
     */
    @NotBlank(message = "新邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String newEmail;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    @Size(min = 6, max = 6, message = "验证码为6位数字")
    @Pattern(regexp = "^\\d{6}$", message = "验证码为6位数字")
    private String verificationCode;
}
