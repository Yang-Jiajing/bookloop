package yjj.trade.yjjtradeos.service;
import yjj.trade.yjjtradeos.entity.Order;

import java.util.Map;

/**
 * 支付宝服务接口
 */
public interface AlipayService {

    /**
     * 创建支付宝JSAPI支付订单
     * @param order 订单信息
     * @param buyerAlipayId 买家支付宝用户ID
     * @return 支付参数（用于唤起支付宝支付）
     */
    Map<String, String> createPayment(Order order, String buyerAlipayId);

    /**
     * 验证支付宝异步回调签名
     * @param params 回调参数
     * @return 是否验证通过
     */
    boolean verifySignature(Map<String, String> params);

    /**
     * 处理支付宝异步回调
     * @param params 回调参数
     * @return 处理结果
     */
    boolean handleNotify(Map<String, String> params);

    /**
     * 执行商家分账
     * @param order 订单信息
     * @return 分账结果
     */
    Map<String, Object> executeProfitSharing(Order order);

    /**
     * 查询支付宝订单状态
     * @param tradeNo 支付宝交易号
     * @return 交易状态
     */
    String queryTrade(String tradeNo);

    /**
     * 关闭支付宝交易
     * @param tradeNo 支付宝交易号
     * @return 是否关闭成功
     */
    boolean closeTrade(String tradeNo);

    /**
     * 支付宝退款
     * @param tradeNo 支付宝交易号
     * @param refundAmount 退款金额
     * @param refundReason 退款原因
     * @return 退款结果（包含退款交易号）
     */
    Map<String, Object> refund(String tradeNo, String refundAmount, String refundReason);
}
