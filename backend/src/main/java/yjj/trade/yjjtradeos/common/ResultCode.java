package yjj.trade.yjjtradeos.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),

    // 用户相关 1000-1999
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_ALREADY_EXIST(1002, "用户已存在"),
    USER_PASSWORD_ERROR(1003, "密码错误"),
    USER_ACCOUNT_DISABLED(1004, "账号已被禁用"),
    USER_TOKEN_INVALID(1005, "Token无效或已过期"),
    USER_TOKEN_EXPIRED(1006, "Token已过期"),
    UNAUTHORIZED(1007, "未登录或登录已过期"),
    FORBIDDEN(1008, "无权限访问"),
    USER_EMAIL_ALREADY_EXIST(1009, "该邮箱已被其他用户使用"),

    // 书籍相关 2000-2999
    BOOK_NOT_EXIST(2001, "书籍不存在"),
    BOOK_ALREADY_SOLD(2002, "书籍已售出"),
    BOOK_NOT_YOURS(2003, "这不是你的书籍"),
    BOOK_IMAGE_UPLOAD_ERROR(2004, "书籍图片上传失败"),

    // 购物车相关 3000-3999
    CART_ITEM_NOT_EXIST(3001, "购物车项不存在"),
    CART_ITEM_ALREADY_EXIST(3002, "购物车已存在该书籍"),

    // 订单相关 4000-4999
    ORDER_NOT_EXIST(4001, "订单不存在"),
    ORDER_ALREADY_PAID(4002, "订单已支付"),
    ORDER_ALREADY_CANCELLED(4003, "订单已取消"),
    ORDER_CANNOT_CANCEL(4004, "订单无法取消"),
    ORDER_STATUS_ERROR(4005, "订单状态错误"),

    // 评价相关 5000-5999
    REVIEW_ALREADY_EXIST(5001, "已经评价过"),
    REVIEW_NOT_EXIST(5002, "评价不存在"),

    // 文件上传相关 6000-6999
    FILE_UPLOAD_ERROR(6001, "文件上传失败"),
    FILE_SIZE_EXCEED(6002, "文件大小超过限制"),
    FILE_TYPE_ERROR(6003, "文件类型错误"),

    // 参数相关 7000-7999
    PARAM_ERROR(7001, "参数错误"),
    PARAM_MISSING(7002, "缺少必要参数");

    private final Integer code;
    private final String message;
}
