package yjj.trade.yjjtradeos.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消息实体类
 */
@Data
@TableName("message")
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 发送者ID（数据库字段：sender_id）
     */
    @TableField("sender_id")
    private Long senderId;

    /**
     * 发送者昵称（非数据库字段，查询时关联获取）
     */
    @TableField(exist = false)
    private String senderNickname;

    /**
     * 发送者昵称（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    @JsonProperty("senderName")
    private String senderName;

    /**
     * 接收者ID（数据库字段：receiver_id）
     */
    @TableField("receiver_id")
    private Long receiverId;

    /**
     * 接收者昵称（非数据库字段，查询时关联获取）
     */
    @TableField(exist = false)
    private String receiverNickname;

    /**
     * 接收者昵称（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    @JsonProperty("receiverName")
    private String receiverName;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息类型：1-文本消息，2-图片消息（数据库字段：message_type）
     */
    @TableField("message_type")
    private Integer messageType;

    /**
     * 图片URL（数据库字段：image_url）
     */
    @TableField("image_url")
    private String imageUrl;

    /**
     * 关联书籍ID（非数据库字段，用于关联书籍信息）
     */
    @TableField(exist = false)
    private Long relatedId;

    /**
     * 关联书籍标题（非数据库字段，查询时关联获取）
     */
    @TableField(exist = false)
    private String relatedBookTitle;

    /**
     * 是否已读：0-未读，1-已读（数据库字段：is_read）
     */
    @TableField("is_read")
    private Integer isRead;

    /**
     * 创建时间（数据库字段：create_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间（非数据库字段，用于前端显示）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(exist = false)
    private LocalDateTime updateTime;
}
