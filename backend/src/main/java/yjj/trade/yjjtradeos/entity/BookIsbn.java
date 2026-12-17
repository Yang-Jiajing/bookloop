package yjj.trade.yjjtradeos.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ISBN 书籍信息实体类
 */
@Data
@TableName("book_isbn")
public class BookIsbn {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * ISBN号
     */
    private String isbn;

    /**
     * 书名（来自聚合数据API，确保一致）
     */
    private String title;

    /**
     * 作者（用户填写）
     */
    private String author;

    /**
     * 出版社（用户填写）
     */
    private String publisher;

    /**
     * 出版日期（用户填写）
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
     * 提交次数（同一ISBN被多少个用户提交过）
     */
    private Integer submitCount;

    /**
     * 置信度分数（0-100）
     */
    private BigDecimal confidenceScore;

    /**
     * 正面投票数
     */
    private Integer positiveVotes;

    /**
     * 负面投票数
     */
    private Integer negativeVotes;

    /**
     * 最后验证时间
     */
    private LocalDateTime lastVerifiedAt;

    /**
     * 是否已验证（多用户投票通过）
     */
    private Boolean verified;

    /**
     * 数据来源：API（聚合数据）、USER（用户提交）
     */
    private String source;

    /**
     * 使用次数（被查询次数）
     */
    private Integer usageCount;

    /**
     * 提交用户ID
     */
    private Long submittedBy;

    /**
     * 提交时间
     */
    private LocalDateTime submittedAt;

    /**
     * 审核管理员ID
     */
    private Long reviewedBy;

    /**
     * 审核时间
     */
    private LocalDateTime reviewedAt;

    /**
     * 审核状态：PENDING（待审核）、APPROVED（已通过）、REJECTED（已拒绝）
     */
    private String reviewStatus;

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
}
