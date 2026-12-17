package yjj.trade.yjjtradeos.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.util.ResourceUtils;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 静态资源配置
 */
@Slf4j
@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Value("${upload.path:/tmp/uploads}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        try {
            // 解析上传路径
            File uploadDir;
            if (uploadPath.startsWith("./")) {
                // 相对路径：基于项目根目录
                String userDir = System.getProperty("user.dir");
                uploadDir = new File(userDir, uploadPath.substring(2));
            } else {
                // 绝对路径
                uploadDir = new File(uploadPath);
            }

            // 规范化路径
            Path normalizedPath = uploadDir.toPath().normalize();
            log.info("静态资源上传目录: {}", normalizedPath.toAbsolutePath());

            // 检查目录是否存在
            if (!Files.exists(normalizedPath)) {
                log.warn("上传目录不存在，将自动创建: {}", normalizedPath.toAbsolutePath());
                Files.createDirectories(normalizedPath);
            }

            // 配置静态资源映射
            // 注意：由于 context-path 是 /api，所以这里不需要包含 /api 前缀
            // 浏览器请求: /api/upload/images/xxx.jpg
            // Spring 内部去掉 context-path 后: /upload/images/xxx.jpg
            // 所以这里配置 /upload/** 而不是 /api/upload/**
            String resourceLocation = "file:" + normalizedPath.toAbsolutePath().toString().replace("\\", "/") + "/";
            log.info("静态资源路径: {}", resourceLocation);

            registry.addResourceHandler("/upload/**")
                    .addResourceLocations(resourceLocation)
                    .setCachePeriod(3600); // 缓存 1 小时

            log.info("静态资源配置完成: /upload/** -> {}", resourceLocation);
        } catch (Exception e) {
            log.error("静态资源配置失败", e);
        }
    }
}
