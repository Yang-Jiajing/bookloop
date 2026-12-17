package yjj.trade.yjjtradeos.controller;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import yjj.trade.yjjtradeos.common.Result;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@Slf4j
@Api(tags = "文件上传")
@RestController
@RequestMapping("/upload")
public class UploadController {

    @Value("${upload.path:}")
    private String uploadPath;

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${server.servlet.context-path:/api}")
    private String contextPath;

    /**
     * 获取上传目录
     */
    private Path getUploadDir(String subDir) throws IOException {
        if (uploadPath == null || uploadPath.isEmpty()) {
            throw new IOException("未配置上传路径，请在 application.yml 中配置 upload.path");
        }

        Path dir = Paths.get(uploadPath, subDir);

        // 检查目录是否存在，不存在则抛出异常
        if (!Files.exists(dir)) {
            String absolutePath = dir.toAbsolutePath().toString();
            throw new IOException("上传目录不存在，请先创建目录: " + absolutePath);
        }

        return dir;
    }

    /**
     * 上传图片
     */
    @ApiOperation("上传图片")
    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        // 验证文件
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只支持图片文件");
        }

        // 验证文件大小（100MB，已移除限制，支持超大图片）
        // 如需限制，可取消下面注释
        // if (file.getSize() > 100 * 1024 * 1024) {
        //     return Result.error("图片大小不能超过 100MB");
        // }

        try {
            // 创建上传目录
            Path uploadDir = getUploadDir("images");

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = UUID.randomUUID().toString() + extension;

            // 保存文件
            Path filePath = uploadDir.resolve(filename);
            log.info("保存文件到: {}", filePath.toAbsolutePath());
            file.transferTo(filePath.toFile());

            // 验证文件是否真的保存成功
            if (Files.exists(filePath)) {
                long fileSize = Files.size(filePath);
                log.info("文件保存成功，大小: {} bytes, 路径: {}", fileSize, filePath.toAbsolutePath());
            } else {
                log.error("文件保存失败，文件不存在: {}", filePath.toAbsolutePath());
                throw new IOException("文件保存失败");
            }

            // 生成访问URL（使用相对路径，通过静态资源配置访问）
            String fileUrl = String.format("/api/upload/images/%s", filename);

            log.info("图片上传成功，返回 URL: {}", fileUrl);
            return Result.success(fileUrl);
        } catch (IOException e) {
            log.error("图片上传失败", e);
            return Result.error("图片上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传文件
     */
    @ApiOperation("上传文件")
    @PostMapping("/file")
    public Result<String> uploadFile(@RequestParam("file") MultipartFile file) {
        // 验证文件
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        // 验证文件大小（10MB）
        if (file.getSize() > 10 * 1024 * 1024) {
            return Result.error("文件大小不能超过 10MB");
        }

        try {
            // 创建上传目录
            Path uploadDir = getUploadDir("files");

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
            String filename = UUID.randomUUID().toString() + extension;

            // 保存文件
            Path filePath = uploadDir.resolve(filename);
            log.info("保存文件到: {}", filePath.toAbsolutePath());
            file.transferTo(filePath.toFile());

            // 生成访问URL（使用相对路径，通过静态资源配置访问）
            String fileUrl = String.format("/api/upload/files/%s", filename);

            log.info("文件上传成功: {}", fileUrl);
            return Result.success(fileUrl);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
}
