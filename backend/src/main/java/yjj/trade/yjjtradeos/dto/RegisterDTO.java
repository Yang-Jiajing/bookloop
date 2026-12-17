package yjj.trade.yjjtradeos.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 用户注册DTO
 */
@Data
public class RegisterDTO {

    /**
     * 学号
     */
    @NotBlank(message = "学号不能为空")
    private String studentId;

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;
}
