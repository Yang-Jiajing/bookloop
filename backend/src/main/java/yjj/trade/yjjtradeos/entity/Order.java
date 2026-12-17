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
 * 订单实体类
 */
@Data
@TableName("`order`")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号（数据库字段：order_no）
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 买家ID（数据库字段：user_id）
     */
    @TableField("user_id")
    private Long buyerId;

    /**
     * 买家昵称（数据库字段：buyer_name）
     */
    @TableField("buyer_name")
    private String buyerNickname;

    /**
     * 买家昵称（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    private String buyerName;

    /**
     * 卖家ID（数据库字段：seller_id）
     */
    @TableField("seller_id")
    private Long sellerId;

    /**
     * 卖家昵称（数据库字段：seller_name）
     */
    @TableField("seller_name")
    private String sellerNickname;

    /**
     * 卖家昵称（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    private String sellerName;

    /**
     * 书籍ID（数据库字段：book_id）
     */
    @TableField("book_id")
    private Long bookId;

    /**
     * 书籍名称（数据库字段：book_title）
     */
    @TableField("book_title")
    private String bookName;

    /**
     * 书籍名称（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    private String bookTitle;

    /**
     * 书籍封面（数据库字段：book_image）
     */
    @TableField("book_image")
    private String bookCover;

    /**
     * 书籍封面（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    private String bookImage;

    /**
     * 书籍数量
     */
    private Integer quantity;

    /**
     * 单价（数据库字段：book_price）
     */
    @TableField("book_price")
    private BigDecimal unitPrice;

    /**
     * 总价（数据库字段：total_amount）
     */
    @TableField("total_amount")
    private BigDecimal totalPrice;

    /**
     * 总价（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    private BigDecimal totalAmount;

    /**
     * 订单状态：PENDING-待支付，PAID-已支付待发货，SHIPPED-已发货待收货，COMPLETED-已完成，CANCELLED-已取消，REFUNDED-已退款
     */
    private String status;

    /**
     * 交易方式：FACE_TO_FACE-面交，EXPRESS-快递（数据库字段：delivery_method）
     */
    @TableField("delivery_method")
    private String tradeMethod;

    /**
     * 交易方式（用于 JSON 映射，前端期望的字段）
     */
    @TableField(exist = false)
    private String deliveryMethod;

    /**
     * 收货地址（数据库字段：delivery_address）
     */
    @TableField("delivery_address")
    private String deliveryAddress;

    /**
     * 支付方式：WECHAT-微信，ALIPAY-支付宝（数据库字段：payment_method）
     */
    @TableField("payment_method")
    private String paymentMethod;

    /**
     * 支付宝交易号（数据库字段：trade_no）
     */
    @TableField("trade_no")
    private String tradeNo;

    /**
     * 支付时间（数据库字段：payment_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("payment_time")
    private LocalDateTime payTime;

    /**
     * 发货时间（数据库字段：shipping_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("shipping_time")
    private LocalDateTime shipTime;

    /**
     * 收货时间（非数据库字段）
     */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime receiveTime;

    /**
     * 完成时间（数据库字段：complete_time）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("complete_time")
    private LocalDateTime finishTime;

    /**
     * 快递单号（数据库字段：tracking_number）
     */
    @TableField("tracking_number")
    private String trackingNumber;

    /**
     * 取消时间（非数据库字段）
     */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime cancelTime;

    /**
     * 备注（非数据库字段）
     */
    @TableField(exist = false)
    private String remark;

    /**
     * 纠纷状态：NO_DISPUTE-无纠纷，IN_DISPUTE-纠纷中，RESOLVED-已解决
     */
    @TableField("dispute_status")
    private String disputeStatus;

    /**
     * 纠纷原因
     */
    @TableField("dispute_reason")
    private String disputeReason;

    /**
     * 纠纷发起时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("dispute_time")
    private LocalDateTime disputeTime;

    /**
     * 纠纷发起人ID
     */
    @TableField("dispute_initiator_id")
    private Long disputeInitiatorId;

    /**
     * 纠纷处理结果：BUYER_REFUND-退款买家，BUYER_REFUSE-拒绝退款
     */
    @TableField("dispute_result")
    private String disputeResult;

    /**
     * 处理人ID（管理员）
     */
    @TableField("dispute_handler_id")
    private Long disputeHandlerId;

    /**
     * 处理时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("dispute_handle_time")
    private LocalDateTime disputeHandleTime;

    /**
     * 处理备注
     */
    @TableField("dispute_remark")
    private String disputeRemark;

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

    // ========== 以下字段不存储在数据库中，仅用于API返回 ==========

    /**
     * 买家纬度（API返回）
     */
    @TableField(exist = false)
    private Double buyerLatitude;

    /**
     * 买家经度（API返回）
     */
    @TableField(exist = false)
    private Double buyerLongitude;

    /**
     * 买家地址（API返回）
     */
    @TableField(exist = false)
    private String buyerAddress;

    /**
     * 买家位置名称（API返回）
     */
    @TableField(exist = false)
    private String buyerLocationName;

    /**
     * 卖家纬度（API返回）
     */
    @TableField(exist = false)
    private Double sellerLatitude;

    /**
     * 卖家经度（API返回）
     */
    @TableField(exist = false)
    private Double sellerLongitude;

    /**
     * 卖家地址（API返回）
     */
    @TableField(exist = false)
    private String sellerAddress;

    /**
     * 卖家位置名称（API返回）
     */
    @TableField(exist = false)
    private String sellerLocationName;
}
