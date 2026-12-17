package yjj.trade.yjjtradeos.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * ISBN 信息投票记录实体类
 */
@Data
@TableName("book_isbn_vote")
public class BookIsbnVote {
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
     * 投票用户ID
     */
    private Long userId;

    /**
     * 是否正确：true=正确，false=错误
     */
    private Boolean isCorrect;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
