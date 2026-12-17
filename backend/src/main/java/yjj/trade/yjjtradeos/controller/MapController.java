package yjj.trade.yjjtradeos.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.service.AMapService;

import java.util.List;
import java.util.Map;

/**
 * 地图相关接口
 */
@RestController
@RequestMapping("/map")
@RequiredArgsConstructor
public class MapController {

    private final AMapService amapService;

    /**
     * 路线规划
     */
    @GetMapping("/route")
    public Result<Map<String, Object>> getRoute(
            @RequestParam String startLat,
            @RequestParam String startLng,
            @RequestParam String endLat,
            @RequestParam String endLng,
            @RequestParam(defaultValue = "0") String mode) {
        Map<String, Object> route = amapService.getRoute(startLat, startLng, endLat, endLng, mode);
        return Result.success(route);
    }

    /**
     * 地址解析（地址转经纬度）
     */
    @GetMapping("/geocode")
    public Result<Map<String, Object>> geocode(@RequestParam String address) {
        Map<String, Object> result = amapService.geocode(address);
        return Result.success(result);
    }

    /**
     * 逆地址解析（经纬度转地址）
     */
    @GetMapping("/regeocode")
    public Result<Map<String, Object>> regeocode(
            @RequestParam String lat,
            @RequestParam String lng) {
        Map<String, Object> result = amapService.regeocode(lat, lng);
        return Result.success(result);
    }

    /**
     * 计算距离
     */
    @GetMapping("/distance")
    public Result<Double> calculateDistance(
            @RequestParam String lat1,
            @RequestParam String lng1,
            @RequestParam String lat2,
            @RequestParam String lng2) {
        double distance = amapService.calculateDistance(lat1, lng1, lat2, lng2);
        return Result.success(distance);
    }

    /**
     * 关键字搜索POI
     */
    @GetMapping("/search/text")
    public Result<List<Map<String, Object>>> textSearch(
            @RequestParam String keyword,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<Map<String, Object>> results = amapService.textSearch(keyword, city, pageSize);
        return Result.success(results);
    }

    /**
     * 周边搜索POI
     */
    @GetMapping("/search/around")
    public Result<List<Map<String, Object>>> aroundSearch(
            @RequestParam String lat,
            @RequestParam String lng,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1000") Integer radius,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<Map<String, Object>> results = amapService.aroundSearch(lat, lng, keyword, radius, pageSize);
        return Result.success(results);
    }
}
