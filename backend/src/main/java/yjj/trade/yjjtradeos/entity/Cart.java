package yjj.trade.yjjtradeos.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车实体类
 */
@Data
@TableName("cart")
public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 购物车ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（数据库字段：user_id）
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 书籍ID（数据库字段：book_id）
     */
    @TableField("book_id")
    private Long bookId;

    /**
     * 书籍名称（非数据库字段，查询时关联获取）
     */
    @TableField(exist = false)
    private String bookName;

    /**
     * 书籍名称（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    private String bookTitle;

    /**
     * 书籍封面（非数据库字段，查询时关联获取）
     */
    @TableField(exist = false)
    private String bookCover;

    /**
     * 书籍封面（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    private String bookImage;

    /**
     * 价格（非数据库字段，查询时关联获取）
     */
    @TableField(exist = false)
    private BigDecimal price;

    /**
     * 价格（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    private BigDecimal bookPrice;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 卖家ID（非数据库字段，查询时关联获取）
     */
    @TableField(exist = false)
    private Long sellerId;

    /**
     * 卖家昵称（非数据库字段，查询时关联获取）
     */
    @TableField(exist = false)
    private String sellerNickname;

    /**
     * 卖家昵称（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    private String sellerName;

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
