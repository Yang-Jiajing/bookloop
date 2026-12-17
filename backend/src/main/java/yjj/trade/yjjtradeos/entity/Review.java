package yjj.trade.yjjtradeos.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评价实体类
 */
@Data
@TableName("review")
public class Review implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 评价ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID（数据库字段：order_id）
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 书籍ID（数据库字段：book_id）
     */
    @TableField("book_id")
    private Long bookId;

    /**
     * 评价者ID（数据库字段：user_id）
     */
    @TableField("user_id")
    private Long reviewerId;

    /**
     * 评价者昵称（数据库字段：user_name）
     */
    @TableField("user_name")
    private String reviewerNickname;

    /**
     * 评价者头像（数据库字段：user_avatar）
     */
    @TableField("user_avatar")
    private String reviewerAvatar;

    /**
     * 被评价者ID（卖家）（数据库字段：seller_id）
     */
    @TableField("seller_id")
    private Long reviewedId;

    /**
     * 被评价者昵称（数据库字段：seller_name）
     */
    @TableField("seller_name")
    private String reviewedNickname;

    /**
     * 评分：1-5星
     */
    private Integer rating;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片，多个图片用逗号分隔
     */
    private String images;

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
