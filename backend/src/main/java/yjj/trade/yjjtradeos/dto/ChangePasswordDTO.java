package yjj.trade.yjjtradeos.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 修改密码DTO
 */
@Data
public class ChangePasswordDTO {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 旧密码
     */
    private String oldPassword;

    /**
     * 新密码
     */
    private String newPassword;
}
