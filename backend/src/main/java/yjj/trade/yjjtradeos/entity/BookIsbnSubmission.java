package yjj.trade.yjjtradeos.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ISBN 书籍信息提交记录实体类
 */
@Data
@TableName("book_isbn_submission")
public class BookIsbnSubmission {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联的book_isbn记录ID
     */
    private Long bookIsbnId;

    /**
     * ISBN号
     */
    private String isbn;

    /**
     * 书名（来自聚合数据API）
     */
    private String title;

    /**
     * 作者
     */
    private String author;

    /**
     * 出版社
     */
    private String publisher;

    /**
     * 出版日期
     */
    private LocalDate publishDate;

    /**
     * 书籍描述（已移除，保存在具体书籍记录中）
     */
    // private String description;

    /**
     * 封面图片URL（已移除，保存在具体书籍记录中）
     */
    // private String coverImage;

    /**
     * 分类
     */
    private String category;

    /**
     * 原价（已移除，保存在具体书籍记录中）
     */
    // private BigDecimal originalPrice;

    /**
     * 提交用户ID
     */
    private Long userId;

    /**
     * 提交IP地址
     */
    private String ipAddress;

    /**
     * 用户代理
     */
    private String userAgent;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * 逻辑删除标志
     */
    @TableLogic
    private Integer deleted;
}
