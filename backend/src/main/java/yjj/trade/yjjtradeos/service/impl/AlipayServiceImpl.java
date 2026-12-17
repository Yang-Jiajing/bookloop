package yjj.trade.yjjtradeos.service.impl;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import yjj.trade.yjjtradeos.entity.Order;
import yjj.trade.yjjtradeos.entity.User;
import yjj.trade.yjjtradeos.service.AlipayService;
import yjj.trade.yjjtradeos.service.OrderService;
import yjj.trade.yjjtradeos.service.UserService;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 支付宝服务实现类（使用HTTP API调用，不依赖SDK）
 */
@Slf4j
@Service
public class AlipayServiceImpl implements AlipayService {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Value("${alipay.app-id:}")
    private String appId;

    @Value("${alipay.alipay-public-key:}")
    private String alipayPublicKey;

    @Value("${alipay.app-private-key:}")
    private String appPrivateKey;

    @Value("${alipay.gateway-url:https://openapi-sandbox.dl.alipaydev.com/gateway.do}")
    private String gatewayUrl;

    @Value("${alipay.notify-url:}")
    private String notifyUrl;

    @Value("${alipay.sign-type:RSA2}")
    private String signType;

    @Value("${alipay.sandbox:true}")
    private boolean sandbox;

    @Value("${alipay.profit-sharing-receiver-pid:}")
    private String profitSharingReceiverPid;

    private static final String CHARSET = "UTF-8";

    @Override
    public Map<String, String> createPayment(Order order, String buyerAlipayId) {
        try {
            log.info("创建支付宝支付订单 - orderNo: {}, amount: {}", 
                    order.getOrderNo(), order.getTotalPrice());

            // 金额格式：保留两位小数
            String amountStr = order.getTotalPrice().setScale(2, java.math.RoundingMode.HALF_UP).toString();
            
            // 商品名称
            String subject = (order.getBookName() != null && !order.getBookName().isEmpty()) 
                    ? order.getBookName() 
                    : "书籍购买";

            // 构建业务参数 - 电脑网站支付
            JSONObject bizContent = new JSONObject();
            bizContent.set("out_trade_no", order.getOrderNo());
            bizContent.set("product_code", "FAST_INSTANT_TRADE_PAY");
            bizContent.set("total_amount", amountStr);
            bizContent.set("subject", subject);

            // 构建公共参数 - 这些参数将放在URL中
            Map<String, String> params = new LinkedHashMap<>();
            params.put("app_id", appId);
            params.put("method", "alipay.trade.page.pay");
            params.put("charset", "UTF-8");
            params.put("sign_type", signType);
            params.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            params.put("version", "1.0");
            params.put("notify_url", notifyUrl);
            //支付宝回调访问的地址
            params.put("return_url", "http://localhost:5173/order/pay-result");
            params.put("biz_content", bizContent.toString());

            log.info("支付宝请求参数(biz_content): {}", bizContent.toString());
            log.info("签名前的参数: {}", params);

            // 生成签名
            String sign = generateSign(params, appPrivateKey);
            params.put("sign", sign);

            log.info("签名后的参数: {}", params);

            // 构建URL，将公共参数放在query string中
            StringBuilder urlBuilder = new StringBuilder(gatewayUrl);
            urlBuilder.append("?app_id=").append(appId);
            urlBuilder.append("&method=alipay.trade.page.pay");
            urlBuilder.append("&charset=UTF-8");
            urlBuilder.append("&sign_type=").append(signType);
            urlBuilder.append("&timestamp=").append(java.net.URLEncoder.encode(params.get("timestamp"), "UTF-8"));
            urlBuilder.append("&version=1.0");
            urlBuilder.append("&notify_url=").append(java.net.URLEncoder.encode(notifyUrl, "UTF-8"));
            urlBuilder.append("&return_url=").append(java.net.URLEncoder.encode("http://localhost:5173/order/pay-result", "UTF-8"));
            urlBuilder.append("&biz_content=").append(java.net.URLEncoder.encode(bizContent.toString(), "UTF-8"));
            urlBuilder.append("&sign=").append(java.net.URLEncoder.encode(sign, "UTF-8"));

            String payUrl = urlBuilder.toString();
            log.info("支付宝支付URL: {}", payUrl);

            // 返回签名后的参数，前端直接跳转
            Map<String, String> payResult = new HashMap<>();
            payResult.put("payUrl", payUrl);
            payResult.put("outTradeNo", order.getOrderNo());
            payResult.put("totalAmount", amountStr);
            payResult.put("subject", subject);
            
            log.info("支付宝支付参数创建成功 - orderNo: {}", order.getOrderNo());
            
            return payResult;

        } catch (Exception e) {
            log.error("创建支付宝支付订单失败 - orderNo: {}", order.getOrderNo(), e);
            throw new RuntimeException("创建支付宝支付订单失败：" + e.getMessage());
        }
    }

    /**
     * 生成签名
     */
    private String generateSign(Map<String, String> params, String privateKey) throws Exception {
        // 1. 按字典序排列参数
        TreeMap<String, String> sortedParams = new TreeMap<>(params);
        
        // 2. 拼接成字符串
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (value != null && !value.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append("&");
                }
                sb.append(key).append("=").append(value);
            }
        }
        String signStr = sb.toString();
        
        log.debug("签名字符串: {}", signStr);
        
        // 3. 使用私钥签名
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(
                Base64.getDecoder().decode(privateKey));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey key = keyFactory.generatePrivate(keySpec);

        Signature signature = Signature.getInstance("SHA256WithRSA");
        signature.initSign(key);
        signature.update(signStr.getBytes(StandardCharsets.UTF_8));
        String sign = Base64.getEncoder().encodeToString(signature.sign());
        
        log.debug("生成的签名: {}", sign);
        
        return sign;
    }

    /**
     * 验证签名
     */
    private boolean verifySign(Map<String, String> params, String sign, String publicKey) throws Exception {
        // 1. 按字典序排列参数
        TreeMap<String, String> sortedParams = new TreeMap<>(params);
        
        // 2. 移除 sign 和 sign_type
        sortedParams.remove("sign");
        sortedParams.remove("sign_type");
        
        // 3. 拼接成字符串
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (value != null && !value.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append("&");
                }
                sb.append(key).append("=").append(value);
            }
        }
        String signStr = sb.toString();
        
        // 4. 验证签名
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey key = keyFactory.generatePublic(
                new X509EncodedKeySpec(Base64.getDecoder().decode(publicKey)));

        Signature signature = Signature.getInstance("SHA256WithRSA");
        signature.initVerify(key);
        signature.update(signStr.getBytes(StandardCharsets.UTF_8));
        return signature.verify(Base64.getDecoder().decode(sign));
    }

    @Override
    public boolean verifySignature(Map<String, String> params) {
        try {
            String sign = params.get("sign");
            if (sign == null || sign.isEmpty()) {
                return false;
            }
            return verifySign(params, sign, alipayPublicKey);
        } catch (Exception e) {
            log.error("验证签名失败", e);
            return false;
        }
    }

    @Override
    public boolean handleNotify(Map<String, String> params) {
        try {
            String tradeStatus = params.get("trade_status");
            String outTradeNo = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");  // 支付宝交易号
            
            log.info("收到支付宝异步回调 - outTradeNo: {}, tradeStatus: {}", outTradeNo, tradeStatus);

            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                Order order = orderService.getOrderByOrderNo(outTradeNo);
                if (order != null && !"PAID".equals(order.getStatus())) {
                    order.setStatus("PAID");
                    order.setPayTime(LocalDateTime.now());
                    order.setPaymentMethod("ALIPAY");
                    order.setTradeNo(tradeNo);  // 保存到数据库字段
                    
                    orderService.updateById(order);
                    
                    log.info("订单支付成功 - orderNo: {}, tradeNo: {}", outTradeNo, tradeNo);
                    return true;
                }
            } else if ("WAIT_BUYER_PAY".equals(tradeStatus)) {
                log.info("等待买家付款 - outTradeNo: {}", outTradeNo);
            } else if ("TRADE_CLOSED".equals(tradeStatus)) {
                log.info("交易已关闭 - outTradeNo: {}", outTradeNo);
            }
            
            return true;
            
        } catch (Exception e) {
            log.error("处理支付宝异步回调失败", e);
            return false;
        }
    }

    @Override
    public Map<String, Object> executeProfitSharing(Order order) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 从订单的 tradeNo 字段获取支付宝交易号
            String tradeNo = order.getTradeNo();
            if (tradeNo == null || tradeNo.isEmpty()) {
                result.put("success", false);
                result.put("message", "未找到支付宝交易号");
                return result;
            }
            
            User seller = userService.getById(order.getSellerId());
            if (seller == null) {
                result.put("success", false);
                result.put("message", "卖家不存在");
                return result;
            }
            
            String sellerAlipayAccount = getSellerAlipayAccount(seller);
            
            if (sellerAlipayAccount == null || sellerAlipayAccount.isEmpty()) {
                log.warn("卖家未绑定支付宝账号，分账将暂存平台账户 - sellerId: {}", seller.getId());
                result.put("success", false);
                result.put("message", "卖家未绑定支付宝账号");
                return result;
            }
            
            // 构建分账参数
            Map<String, String> params = new LinkedHashMap<>();
            params.put("app_id", appId);
            params.put("method", "alipay.trade.profitsharing");
            params.put("charset", CHARSET);
            params.put("sign_type", signType);
            params.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            params.put("version", "1.0");
            params.put("notify_url", notifyUrl);
            
            JSONObject bizContent = new JSONObject();
            bizContent.set("trade_no", tradeNo);
            bizContent.set("out_request_no", order.getOrderNo() + "_profit");
            bizContent.set("receiver", "[{\"account\":\"" + sellerAlipayAccount + "\",\"amount\":\"" + 
                    order.getTotalPrice().setScale(2, java.math.RoundingMode.HALF_UP).toString() + 
                    "\",\"desc\":\"书籍交易分账\"}]");
            
            params.put("biz_content", bizContent.toString());
            
            // 生成签名
            String sign = generateSign(params, appPrivateKey);
            params.put("sign", sign);
            
            // 转换为 Object 类型才能传递给 form 方法
            Map<String, Object> paramsForForm = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                paramsForForm.put(entry.getKey(), entry.getValue());
            }
            
            HttpResponse response = HttpRequest.post(gatewayUrl)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .form(paramsForForm)
                    .execute();
            
            JSONObject responseJson = JSONUtil.parseObj(response.body())
                    .getJSONObject("alipay_trade_profitsharing_response");
            
            if ("10000".equals(responseJson.getStr("code"))) {
                result.put("success", true);
                result.put("message", "分账成功");
                result.put("profitSharingNo", responseJson.getStr("profit_sharing_no"));
            } else {
                result.put("success", false);
                result.put("message", "分账失败：" + responseJson.getStr("sub_msg"));
            }
            
        } catch (Exception e) {
            log.error("执行分账失败", e);
            result.put("success", false);
            result.put("message", "分账异常：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    public String queryTrade(String tradeNo) {
        try {
            Map<String, String> params = new LinkedHashMap<>();
            params.put("app_id", appId);
            params.put("method", "alipay.trade.query");
            params.put("charset", CHARSET);
            params.put("sign_type", signType);
            params.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            params.put("version", "1.0");
            
            JSONObject bizContent = new JSONObject();
            bizContent.set("out_trade_no", tradeNo);
            params.put("biz_content", bizContent.toString());
            
            // 生成签名
            String sign = generateSign(params, appPrivateKey);
            params.put("sign", sign);
            
            // 转换为 Object 类型才能传递给 form 方法
            Map<String, Object> paramsForForm = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                paramsForForm.put(entry.getKey(), entry.getValue());
            }
            
            HttpResponse response = HttpRequest.post(gatewayUrl)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .form(paramsForForm)
                    .execute();
            
            JSONObject responseJson = JSONUtil.parseObj(response.body())
                    .getJSONObject("alipay_trade_query_response");
            
            if ("10000".equals(responseJson.getStr("code"))) {
                return responseJson.getStr("trade_status");
            } else {
                log.error("查询交易失败: {}", responseJson.getStr("sub_msg"));
                return null;
            }
            
        } catch (Exception e) {
            log.error("查询交易异常", e);
            return null;
        }
    }

    @Override
    public boolean closeTrade(String tradeNo) {
        try {
            Map<String, String> params = new LinkedHashMap<>();
            params.put("app_id", appId);
            params.put("method", "alipay.trade.close");
            params.put("charset", CHARSET);
            params.put("sign_type", signType);
            params.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            params.put("version", "1.0");
            
            JSONObject bizContent = new JSONObject();
            bizContent.set("out_trade_no", tradeNo);
            params.put("biz_content", bizContent.toString());
            
            // 生成签名
            String sign = generateSign(params, appPrivateKey);
            params.put("sign", sign);
            
            // 转换为 Object 类型才能传递给 form 方法
            Map<String, Object> paramsForForm = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                paramsForForm.put(entry.getKey(), entry.getValue());
            }
            
            HttpResponse response = HttpRequest.post(gatewayUrl)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .form(paramsForForm)
                    .execute();
            
            JSONObject responseJson = JSONUtil.parseObj(response.body())
                    .getJSONObject("alipay_trade_close_response");
            
            return "10000".equals(responseJson.getStr("code"));
            
        } catch (Exception e) {
            log.error("关闭交易异常", e);
            return false;
        }
    }

    /**
     * 支付宝退款
     * 文档：https://opendocs.alipay.com/apis/028f9n
     */
    @Override
    public Map<String, Object> refund(String tradeNo, String refundAmount, String refundReason) {
        log.info("执行支付宝退款 - tradeNo: {}, amount: {}, reason: {}", tradeNo, refundAmount, refundReason);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        
        try {
            // 构建业务参数（biz_content 内部也需要按字典序排列）
            Map<String, String> bizContentMap = new LinkedHashMap<>();
            bizContentMap.put("out_request_no", tradeNo);              // 商户退款请求号
            bizContentMap.put("refund_amount", refundAmount);         // 退款金额
            bizContentMap.put("refund_reason", refundReason);         // 退款原因
            bizContentMap.put("trade_no", tradeNo);                  // 支付宝交易号
            
            // 时间戳（沙箱环境要求参与签名）
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            
            // 构建参与签名的公共参数（包含 charset 和 timestamp，沙箱环境要求）
            Map<String, String> params = new LinkedHashMap<>();
            params.put("app_id", appId);
            params.put("biz_content", JSON.toJSONString(bizContentMap));
            params.put("charset", "UTF-8");                          // 沙箱环境要求参与签名
            params.put("method", "alipay.trade.refund");
            params.put("sign_type", signType);
            params.put("timestamp", timestamp);                       // 沙箱环境要求参与签名
            params.put("version", "1.0");
            
            log.info("退款业务参数: {}", bizContentMap);
            
            // 生成签名
            String sign = generateSign(params, appPrivateKey);
            
            // 构建完整的 URL
            StringBuilder urlBuilder = new StringBuilder(gatewayUrl);
            urlBuilder.append("?app_id=").append(URLEncoder.encode(appId, "UTF-8"));
            urlBuilder.append("&biz_content=").append(URLEncoder.encode(JSON.toJSONString(bizContentMap), "UTF-8"));
            urlBuilder.append("&charset=").append(URLEncoder.encode("UTF-8", "UTF-8"));
            urlBuilder.append("&method=").append(URLEncoder.encode("alipay.trade.refund", "UTF-8"));
            urlBuilder.append("&sign_type=").append(URLEncoder.encode(signType, "UTF-8"));
            urlBuilder.append("&timestamp=").append(URLEncoder.encode(timestamp, "UTF-8"));
            urlBuilder.append("&version=").append(URLEncoder.encode("1.0", "UTF-8"));
            urlBuilder.append("&sign=").append(URLEncoder.encode(sign, "UTF-8"));
            
            String url = urlBuilder.toString();
            log.info("支付宝退款请求URL: {}", url);
            
            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "text/plain")
                    .execute();
            
            String responseBody = response.body();
            log.info("支付宝退款响应: {}", responseBody);
            
            JSONObject responseJson = JSONUtil.parseObj(responseBody)
                    .getJSONObject("alipay_trade_refund_response");
            
            String code = responseJson.getStr("code");
            result.put("code", code);
            result.put("msg", responseJson.getStr("msg"));
            
            if ("10000".equals(code)) {
                // 退款成功
                result.put("success", true);
                result.put("trade_no", responseJson.getStr("trade_no"));
                result.put("out_trade_no", responseJson.getStr("out_trade_no"));
                result.put("buyer_logon_id", responseJson.getStr("buyer_logon_id"));
                result.put("refund_fee", responseJson.getStr("refund_fee"));
                result.put("gmt_refund_pay", responseJson.getStr("gmt_refund_pay"));
                
                log.info("支付宝退款成功 - tradeNo: {}, refundFee: {}", tradeNo, responseJson.get("refund_fee"));
            } else {
                // 退款失败
                result.put("success", false);
                result.put("sub_code", responseJson.getStr("sub_code"));
                result.put("sub_msg", responseJson.getStr("sub_msg"));
                log.warn("支付宝退款失败 - code: {}, msg: {}", code, responseJson.getStr("msg"));
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("支付宝退款异常", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return result;
        }
    }

    /**
     * 获取卖家支付宝账户
     * 注意：实际使用时，应该从用户表中的alipayAccount字段获取
     */
    private String getSellerAlipayAccount(User seller) {
        // 如果用户表有 alipay_account 字段，应该直接查询
        // 目前使用商家PID作为收款账户
        if (profitSharingReceiverPid != null && !profitSharingReceiverPid.isEmpty()) {
            return profitSharingReceiverPid;
        }
        return null;
    }
}
