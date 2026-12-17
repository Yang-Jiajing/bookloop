package yjj.trade.yjjtradeos.service;
import java.util.List;
import java.util.Map;

/**
 * 高德地图服务接口
 */
public interface AMapService {

    /**
     * 路线规划
     * @param startLat 起点纬度
     * @param startLng 起点经度
     * @param endLat 终点纬度
     * @param endLng 终点经度
     * @param mode 出行方式：0-步行，1-驾车，2-骑行
     * @return 路线信息
     */
    Map<String, Object> getRoute(String startLat, String startLng, String endLat, String endLng, String mode);

    /**
     * 地址解析（地址转经纬度）
     * @param address 地址
     * @return 经纬度信息
     */
    Map<String, Object> geocode(String address);

    /**
     * 逆地址解析（经纬度转地址）
     * @param lat 纬度
     * @param lng 经度
     * @return 地址信息
     */
    Map<String, Object> regeocode(String lat, String lng);

    /**
     * 计算两点距离（使用Haversine公式）
     * @param lat1 第一点纬度
     * @param lng1 第一点经度
     * @param lat2 第二点纬度
     * @param lng2 第二点经度
     * @return 距离（米）
     */
    double calculateDistance(String lat1, String lng1, String lat2, String lng2);

    /**
     * 关键字搜索POI
     * @param keyword 关键字
     * @param city 城市（可选）
     * @param pageSize 返回数量
     * @return POI列表
     */
    List<Map<String, Object>> textSearch(String keyword, String city, Integer pageSize);

    /**
     * 周边搜索POI
     * @param lat 中心点纬度
     * @param lng 中心点经度
     * @param keyword 关键字
     * @param radius 半径（米）
     * @param pageSize 返回数量
     * @return POI列表
     */
    List<Map<String, Object>> aroundSearch(String lat, String lng, String keyword, Integer radius, Integer pageSize);
}
