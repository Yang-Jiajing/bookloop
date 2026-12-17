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
 * 收藏实体类
 */
@Data
@TableName("favorite")
public class Favorite implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 收藏ID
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
     * 书籍封面（非数据库字段，查询时关联获取）
     */
    @TableField(exist = false)
    private String bookCover;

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
     * 创建时间（数据库字段：create_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间（数据库中没有此字段）
     */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
