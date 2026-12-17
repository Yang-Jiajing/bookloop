package yjj.trade.yjjtradeos.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * 支付宝配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "alipay")
@Component
public class AlipayConfig {

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 支付宝公钥
     */
    private String alipayPublicKey;

    /**
     * 应用私钥
     */
    private String appPrivateKey;

    /**
     * 支付宝网关
     */
    private String gatewayUrl = "https://openapi.alipaydev.com/gateway.do";

    /**
     * 回调地址
     */
    private String notifyUrl;

    /**
     * 签名方式
     */
    private String signType = "RSA2";

    /**
     * 是否沙箱模式
     */
    private boolean sandbox = true;

    /**
     * 商家分账接收方PID（用于分账功能）
     */
    private String profitSharingReceiverPid;

    /**
     * 分账比例（卖家分账比例，0-100）
     */
    private String profitSharingRatio = "100";
}
