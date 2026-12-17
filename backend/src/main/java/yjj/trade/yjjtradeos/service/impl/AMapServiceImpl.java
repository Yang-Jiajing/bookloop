package yjj.trade.yjjtradeos.service.impl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import yjj.trade.yjjtradeos.config.AMapConfig;
import yjj.trade.yjjtradeos.service.AMapService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 高德地图服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AMapServiceImpl implements AMapService {

    private final AMapConfig amapConfig;
    private final RestTemplate restTemplate;

    @Override
    public Map<String, Object> getRoute(String startLat, String startLng, String endLat, String endLng, String mode) {
        try {
            String url = String.format(
                    "%s/v3/direction/driving?origin=%s,%s&destination=%s,%s&key=%s",
                    amapConfig.getBaseUrl(),
                    startLng, startLat,  // 高德地图经纬度顺序：经度,纬度
                    endLng, endLat,
                    amapConfig.getWebApiKey()
            );

            log.info("调用高德路线规划API: {}", url);

            String response = restTemplate.getForObject(url, String.class);
            JSONObject json = JSON.parseObject(response);

            log.info("高德路线规划响应: {}", json);

            if (json.getInteger("status") != 1) {
                log.error("路线规划失败: {}", json.getString("info"));
                throw new RuntimeException("路线规划失败: " + json.getString("info"));
            }

            JSONObject result = json.getJSONObject("route");
            if (result == null || result.getJSONArray("paths") == null || result.getJSONArray("paths").isEmpty()) {
                throw new RuntimeException("未找到可行路线");
            }

            JSONArray paths = result.getJSONArray("paths");
            JSONObject path = paths.getJSONObject(0);

            Map<String, Object> routeInfo = new HashMap<>();
            routeInfo.put("distance", path.getInteger("distance"));  // 距离（米）
            routeInfo.put("duration", path.getInteger("duration"));  // 预计时间（秒）
            routeInfo.put("polyline", path.getString("polyline"));    // 路线编码

            // 解析路线步骤
            JSONArray steps = path.getJSONArray("steps");
            List<Map<String, Object>> stepList = new ArrayList<>();
            if (steps != null) {
                for (int i = 0; i < steps.size(); i++) {
                    JSONObject step = steps.getJSONObject(i);
                    Map<String, Object> stepInfo = new HashMap<>();
                    stepInfo.put("instruction", step.getString("instruction"));
                    stepInfo.put("distance", step.getInteger("distance"));
                    stepInfo.put("duration", step.getInteger("duration"));
                    stepList.add(stepInfo);
                }
            }
            routeInfo.put("steps", stepList);

            return routeInfo;
        } catch (Exception e) {
            log.error("路线规划异常", e);
            throw new RuntimeException("路线规划失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> geocode(String address) {
        try {
            String url = String.format(
                    "%s/v3/geocode/geo?key=%s&address=%s",
                    amapConfig.getBaseUrl(),
                    amapConfig.getWebApiKey(),
                    address
            );

            log.info("调用高德地理编码API: {}", url);

            String response = restTemplate.getForObject(url, String.class);
            JSONObject json = JSON.parseObject(response);

            log.info("高德地理编码响应: {}", json);

            if (json.getInteger("status") != 1) {
                log.error("地理编码失败: {}", json.getString("info"));
                throw new RuntimeException("地理编码失败: " + json.getString("info"));
            }

            JSONArray geocodes = json.getJSONArray("geocodes");
            if (geocodes == null || geocodes.isEmpty()) {
                throw new RuntimeException("未找到地址");
            }

            JSONObject geocode = geocodes.getJSONObject(0);
            String[] location = geocode.getString("location").split(",");

            Map<String, Object> result = new HashMap<>();
            result.put("longitude", Double.parseDouble(location[0]));  // 经度
            result.put("latitude", Double.parseDouble(location[1]));    // 纬度
            result.put("formattedAddress", geocode.getString("formatted_address"));
            result.put("province", geocode.getString("province"));
            result.put("city", geocode.getString("city"));
            result.put("district", geocode.getString("district"));

            return result;
        } catch (Exception e) {
            log.error("地理编码异常", e);
            throw new RuntimeException("地理编码失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> regeocode(String lat, String lng) {
        try {
            String url = String.format(
                    "%s/v3/geocode/regeo?key=%s&location=%s,%s",
                    amapConfig.getBaseUrl(),
                    amapConfig.getWebApiKey(),
                    lng, lat  // 高德地图经纬度顺序：经度,纬度
            );

            log.info("调用高德逆地理编码API: {}", url);

            String response = restTemplate.getForObject(url, String.class);
            JSONObject json = JSON.parseObject(response);

            log.info("高德逆地理编码响应: {}", json);

            if (json.getInteger("status") != 1) {
                log.error("逆地理编码失败: {}", json.getString("info"));
                throw new RuntimeException("逆地理编码失败: " + json.getString("info"));
            }

            JSONObject regeocode = json.getJSONObject("regeocode");
            if (regeocode == null) {
                throw new RuntimeException("未找到地址信息");
            }

            JSONObject addressComponent = regeocode.getJSONObject("addressComponent");

            Map<String, Object> result = new HashMap<>();
            result.put("formattedAddress", regeocode.getString("formatted_address"));
            result.put("province", addressComponent.getString("province"));
            result.put("city", addressComponent.getString("city"));
            result.put("district", addressComponent.getString("district"));
            result.put("street", addressComponent.getString("street"));
            result.put("streetNumber", addressComponent.getString("streetNumber"));

            return result;
        } catch (Exception e) {
            log.error("逆地理编码异常", e);
            throw new RuntimeException("逆地理编码失败: " + e.getMessage());
        }
    }

    @Override
    public double calculateDistance(String lat1, String lng1, String lat2, String lng2) {
        // 使用Haversine公式计算两点之间的距离
        double earthRadius = 6371000; // 地球半径，单位：米
        double dLat = Math.toRadians(Double.parseDouble(lat2) - Double.parseDouble(lat1));
        double dLng = Math.toRadians(Double.parseDouble(lng2) - Double.parseDouble(lng1));

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(Double.parseDouble(lat1))) *
                        Math.cos(Math.toRadians(Double.parseDouble(lat2))) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return earthRadius * c;
    }

    @Override
    public List<Map<String, Object>> textSearch(String keyword, String city, Integer pageSize) {
        try {
            String url = String.format(
                    "%s/v5/place/text?key=%s&keywords=%s&city=%s&pageSize=%d",
                    amapConfig.getBaseUrl(),
                    amapConfig.getWebApiKey(),
                    keyword,
                    city != null ? city : "",
                    pageSize != null ? pageSize : 10
            );

            log.info("调用高德关键字搜索API: {}", url);

            String response = restTemplate.getForObject(url, String.class);
            JSONObject json = JSON.parseObject(response);

            log.info("高德关键字搜索响应: {}", json);

            if (json.getInteger("status") != 1) {
                log.error("关键字搜索失败: {}", json.getString("info"));
                throw new RuntimeException("关键字搜索失败: " + json.getString("info"));
            }

            JSONArray pois = json.getJSONArray("pois");
            List<Map<String, Object>> resultList = new ArrayList<>();

            if (pois != null && !pois.isEmpty()) {
                for (int i = 0; i < pois.size(); i++) {
                    JSONObject poi = pois.getJSONObject(i);
                    String[] location = poi.getString("location").split(",");

                    Map<String, Object> poiInfo = new HashMap<>();
                    poiInfo.put("id", poi.getString("id"));
                    poiInfo.put("name", poi.getString("name"));
                    poiInfo.put("address", poi.getString("address"));
                    poiInfo.put("longitude", Double.parseDouble(location[0]));
                    poiInfo.put("latitude", Double.parseDouble(location[1]));
                    poiInfo.put("distance", poi.getInteger("distance"));

                    resultList.add(poiInfo);
                }
            }

            return resultList;
        } catch (Exception e) {
            log.error("关键字搜索异常", e);
            throw new RuntimeException("关键字搜索失败: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> aroundSearch(String lat, String lng, String keyword, Integer radius, Integer pageSize) {
        try {
            String url = String.format(
                    "%s/v5/place/around?key=%s&keywords=%s&location=%s,%s&radius=%d&pageSize=%d",
                    amapConfig.getBaseUrl(),
                    amapConfig.getWebApiKey(),
                    keyword != null ? keyword : "",
                    lng, lat,  // 高德地图经纬度顺序：经度,纬度
                    radius != null ? radius : 1000,
                    pageSize != null ? pageSize : 10
            );

            log.info("调用高德周边搜索API: {}", url);

            String response = restTemplate.getForObject(url, String.class);
            JSONObject json = JSON.parseObject(response);

            log.info("高德周边搜索响应: {}", json);

            if (json.getInteger("status") != 1) {
                log.error("周边搜索失败: {}", json.getString("info"));
                throw new RuntimeException("周边搜索失败: " + json.getString("info"));
            }

            JSONArray pois = json.getJSONArray("pois");
            List<Map<String, Object>> resultList = new ArrayList<>();

            if (pois != null && !pois.isEmpty()) {
                for (int i = 0; i < pois.size(); i++) {
                    JSONObject poi = pois.getJSONObject(i);
                    String[] location = poi.getString("location").split(",");

                    Map<String, Object> poiInfo = new HashMap<>();
                    poiInfo.put("id", poi.getString("id"));
                    poiInfo.put("name", poi.getString("name"));
                    poiInfo.put("address", poi.getString("address"));
                    poiInfo.put("longitude", Double.parseDouble(location[0]));
                    poiInfo.put("latitude", Double.parseDouble(location[1]));
                    poiInfo.put("distance", poi.getInteger("distance"));

                    resultList.add(poiInfo);
                }
            }

            return resultList;
        } catch (Exception e) {
            log.error("周边搜索异常", e);
            throw new RuntimeException("周边搜索失败: " + e.getMessage());
        }
    }
}
