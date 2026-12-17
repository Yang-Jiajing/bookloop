package yjj.trade.yjjtradeos.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 设置位置DTO
 */
@Data
public class SetLocationDTO {

    /**
     * 纬度
     */
    @NotNull(message = "纬度不能为空")
    @DecimalMin(value = "-90.0", message = "纬度范围-90到90")
    @DecimalMax(value = "90.0", message = "纬度范围-90到90")
    private Double latitude;

    /**
     * 经度
     */
    @NotNull(message = "经度不能为空")
    @DecimalMin(value = "-180.0", message = "经度范围-180到180")
    @DecimalMax(value = "180.0", message = "经度范围-180到180")
    private Double longitude;

    /**
     * 地址
     */
    @NotBlank(message = "地址不能为空")
    private String locationAddress;

    /**
     * 位置名称
     */
    @NotBlank(message = "位置名称不能为空")
    private String locationName;
}
