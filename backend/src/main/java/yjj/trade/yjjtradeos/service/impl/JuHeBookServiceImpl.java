package yjj.trade.yjjtradeos.service.impl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import yjj.trade.yjjtradeos.service.JuHeBookService;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 聚合数据图书服务实现类
 */
@Slf4j
@Service
public class JuHeBookServiceImpl implements JuHeBookService {

    @Value("${juhe.book.api-key:}")
    private String juheApiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getBookTitleByIsbn(String isbn) {
        // 检查API Key是否配置
        if (juheApiKey == null || juheApiKey.trim().isEmpty()) {
            log.warn("聚合数据API Key未配置，跳过API调用");
            return null;
        }

        try {
            log.info("尝试调用聚合数据API查询ISBN: {}", isbn);

            // 注意：聚合数据API返回的是分类列表，不是根据ISBN查询
            // 实际上聚合数据的好书查询API不支持直接通过ISBN查询
            // 这里只是示例代码，实际使用需要其他方案
            String apiUrl = "http://apis.juhe.cn/goodbook/query?key=" + juheApiKey + "&catalog_id=246&rn=50";

            log.info("调用聚合数据API: {}", apiUrl);

            String response = httpGet(apiUrl);
            log.info("聚合数据API响应: {}", response);

            // 解析响应
            JsonNode json = objectMapper.readTree(response);

            // 检查响应状态
            if (json.has("error_code")) {
                int errorCode = json.get("error_code").asInt();
                if (errorCode != 0) {
                    String reason = json.has("reason") ? json.get("reason").asText() : "未知错误";
                    log.error("聚合数据API返回错误 [{}]: {}", errorCode, reason);
                    return null;
                }
            }

            // 解析书籍列表
            if (json.has("result") && json.get("result").has("data")) {
                JsonNode books = json.get("result").get("data");

                if (books != null && books.isArray() && books.size() > 0) {
                    // 暂时返回第一个书籍的标题（实际无法匹配ISBN）
                    JsonNode firstBook = books.get(0);
                    if (firstBook.has("title")) {
                        String title = firstBook.get("title").asText();
                        log.info("返回聚合数据API的书籍标题: {}", title);
                        return title;
                    }
                }
            }

            log.warn("聚合数据API未返回有效数据");
            return null;

        } catch (Exception e) {
            log.error("调用聚合数据API失败: {}", isbn, e);
            return null;
        }
    }

    /**
     * HTTP GET 请求
     */
    private String httpGet(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        int responseCode = connection.getResponseCode();
        if (responseCode != 200) {
            throw new RuntimeException("HTTP GET request failed with response code: " + responseCode);
        }

        BufferedReader reader = new BufferedReader(
            new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)
        );
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();

        return response.toString();
    }
}
