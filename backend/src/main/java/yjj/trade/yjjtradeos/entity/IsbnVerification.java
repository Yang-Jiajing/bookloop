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
 * ISBN验证实体类
 */
@Data
@TableName("isbn_verification")
public class IsbnVerification implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 验证ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 书籍ID
     */
    @TableField("book_id")
    private Long bookId;

    /**
     * ISBN编号
     */
    private String isbn;

    /**
     * 验证状态：PENDING-待验证，VERIFIED-已验证，REJECTED-已拒绝
     */
    @TableField("verification_status")
    private String verificationStatus;

    /**
     * 正确票数
     */
    @TableField("correct_votes")
    private Integer correctVotes;

    /**
     * 错误票数
     */
    @TableField("wrong_votes")
    private Integer wrongVotes;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("update_time")
    private LocalDateTime updateTime;
}
