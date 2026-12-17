package yjj.trade.yjjtradeos.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 书籍实体类
 */
@Data
@TableName("book")
public class Book implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 书籍ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 书籍名称（用于 JSON 映射，前端发送 title 字段）
     */
    @JsonProperty("title")
    @TableField(exist = false)
    private String title;

    /**
     * 书籍名称（数据库字段：title）
     */
    @TableField("title")
    private String bookName;

    /**
     * 作者
     */
    private String author;

    /**
     * ISBN
     */
    private String isbn;

    /**
     * 出版社
     */
    private String publisher;

    /**
     * 出版日期（数据库字段：publish_date）
     */
    @TableField("publish_date")
    private String publishDate;

    /**
     * 分类：TEXTBOOK-教材，LITERATURE-文学，SCIENCE-科技，ART-艺术，OTHER-其他
     */
    private String category;

    /**
     * 新旧程度：NEW-全新，GOOD-九成新，ACCEPTABLE-八成新，POOR-七成新，DAMAGED-六成新及以下
     */
    @TableField("`condition`")
    private String condition;

    /**
     * 价格（元）
     */
    private BigDecimal price;

    /**
     * 原价（元）
     */
    private BigDecimal originalPrice;

    /**
     * 封面图片（数据库字段：cover_image）
     */
    @TableField("cover_image")
    private String coverImage;

    /**
     * 详情图片，多个图片用逗号分隔（数据库字段：images）
     */
    @TableField("images")
    private String detailImages;

    /**
     * 详情图片数组（用于前端交互，非数据库字段）
     */
    @TableField(exist = false)
    private String[] images;

    /**
     * 书籍描述
     */
    private String description;

    /**
     * 卖家ID（数据库字段：seller_id）
     */
    @TableField("seller_id")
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
     * 卖家手机号（非数据库字段，查询时关联获取）
     */
    @TableField(exist = false)
    private String sellerPhone;

    /**
     * 卖家信誉分（非数据库字段，查询时关联获取）
     */
    @TableField(exist = false)
    private Integer sellerCreditScore;

    /**
     * 库存数量（数据库字段：stock）
     */
    @TableField("stock")
    private Integer stock;

    /**
     * 销量（非数据库字段）
     */
    @TableField(exist = false)
    private Integer sales;

    /**
     * 书籍状态：AVAILABLE-在售，SOLD-已售出，RESERVED-已预订，OFF_SHELF-已下架
     */
    private String status;

    /**
     * 交易方式（非数据库字段）
     */
    @TableField(exist = false)
    private Integer tradeMethod;

    /**
     * 浏览次数（数据库字段：view_count）
     */
    @TableField("view_count")
    private Integer viewCount;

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
