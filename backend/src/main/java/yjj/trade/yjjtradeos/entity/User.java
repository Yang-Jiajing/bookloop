package yjj.trade.yjjtradeos.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
@TableName("`user`")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 学号（数据库字段：student_id）
     */
    @TableField("student_id")
    private String studentId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    @JsonIgnore
    private String password;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 纬度（自提点）
     */
    private Double latitude;

    /**
     * 经度（自提点）
     */
    private Double longitude;

    /**
     * 地址（自提点）
     */
    @TableField("location_address")
    private String locationAddress;

    /**
     * 位置名称（自提点）
     */
    @TableField("location_name")
    private String locationName;

    /**
     * 信誉分（数据库字段：credit_score）
     */
    @TableField("credit_score")
    private Integer creditScore;

    /**
     * 账号状态：0-禁用，1-正常
     */
    private Integer status;

    /**
     * 角色：USER-普通用户, ADMIN-管理员
     */
    private String role;

    /**
     * 登录令牌（单点登录用）
     */
    @TableField("login_token")
    @JsonIgnore
    private String loginToken;

    /**
     * 创建时间（数据库字段：create_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间（数据库字段：update_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("update_time")
    private LocalDateTime updateTime;
}
