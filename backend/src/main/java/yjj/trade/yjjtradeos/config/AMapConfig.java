package yjj.trade.yjjtradeos.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 高德地图配置类
 */
@Configuration
@ConfigurationProperties(prefix = "amap")
@Data
public class AMapConfig {

    /**
     * 高德地图Web服务API Key
     */
    private String webApiKey;

    /**
     * 高德地图JavaScript API Key
     */
    private String jsApiKey;

    /**
     * 高德地图API基础URL
     */
    private String baseUrl = "https://restapi.amap.com";
}
