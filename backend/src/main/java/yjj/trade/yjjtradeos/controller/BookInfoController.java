package yjj.trade.yjjtradeos.controller;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.entity.BookIsbn;
import yjj.trade.yjjtradeos.service.BookIsbnService;
import yjj.trade.yjjtradeos.service.BookInfoService;

import javax.annotation.Resource;

/**
 * 书籍信息查询控制器
 */
@Slf4j
@Api(tags = "书籍信息查询")
@RestController
@RequestMapping("/book-info")
public class BookInfoController {

    private final BookInfoService bookInfoService;
    private final BookIsbnService bookIsbnService;

    public BookInfoController(BookInfoService bookInfoService, BookIsbnService bookIsbnService) {
        this.bookInfoService = bookInfoService;
        this.bookIsbnService = bookIsbnService;
    }

    /**
     * 根据 ISBN 查询书籍信息
     */
    @ApiOperation("根据 ISBN 查询书籍信息")
    @GetMapping("/isbn/{isbn}")
    public Result<BookInfoDTO> getBookInfoByIsbn(@PathVariable String isbn) {
        log.info("查询书籍信息, ISBN: {}", isbn);
        try {
            BookInfoDTO bookInfo = bookInfoService.getBookInfoByIsbn(isbn);

            // 检查是否找到书籍信息
            if (bookInfo == null || bookInfo.getTitle() == null) {
                log.warn("未找到ISBN对应的书籍信息: {}", isbn);
                return Result.error("未找到该ISBN对应的书籍信息，请检查ISBN是否正确");
            }

            return Result.success(bookInfo);
        } catch (Exception e) {
            log.error("查询书籍信息失败, ISBN: {}", isbn, e);
            return Result.error("查询书籍信息失败: " + e.getMessage());
        }
    }

    /**
     * 根据书名和作者查询书籍信息
     */
    @ApiOperation("根据书名和作者查询书籍信息")
    @GetMapping("/search")
    public Result<BookInfoDTO> searchBookInfo(
            @RequestParam String title,
            @RequestParam(required = false) String author) {
        log.info("搜索书籍信息, 书名: {}, 作者: {}", title, author);
        try {
            BookInfoDTO bookInfo = bookInfoService.searchBookInfo(title, author);
            return Result.success(bookInfo);
        } catch (Exception e) {
            log.error("搜索书籍信息失败, 书名: {}, 作者: {}", title, author, e);
            return Result.error("搜索书籍信息失败: " + e.getMessage());
        }
    }

    /**
     * 提交 ISBN 书籍信息到自建数据库
     */
    @ApiOperation("提交 ISBN 书籍信息")
    @PostMapping("/isbn-submit")
    public Result<String> submitBookIsbnInfo(@RequestBody BookInfoDTO bookInfo, @RequestHeader(value = "Authorization", required = false) String token) {
        log.info("提交 ISBN 书籍信息: isbn={}, title={}", bookInfo.getIsbn(), bookInfo.getTitle());

        try {
            // 参数校验
            if (bookInfo.getIsbn() == null || bookInfo.getIsbn().trim().isEmpty()) {
                log.warn("ISBN为空");
                return Result.error("ISBN不能为空");
            }

            if (bookInfo.getTitle() == null || bookInfo.getTitle().trim().isEmpty()) {
                log.warn("书名为空");
                return Result.error("书名不能为空");
            }

            // 从 token 中获取用户ID（简化处理，实际应该从JWT中解析）
            Long userId = getUserIdFromToken(token);

            bookIsbnService.submitBookInfo(userId, bookInfo);

            return Result.success("提交成功，感谢您的贡献！");
        } catch (IllegalArgumentException e) {
            log.warn("提交参数错误: {}", e.getMessage());
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("提交 ISBN 信息失败", e);
            return Result.error("提交失败: " + e.getMessage());
        }
    }

    /**
     * 获取 ISBN 书籍信息详情（包含验证信息）
     */
    @ApiOperation("获取 ISBN 书籍信息详情")
    @GetMapping("/isbn-detail/{isbn}")
    public Result<BookIsbn> getBookIsbnDetail(@PathVariable String isbn) {
        log.info("查询 ISBN 详情: {}", isbn);

        try {
            BookIsbn bookIsbn = bookIsbnService.getBookIsbnDetail(isbn);

            if (bookIsbn == null) {
                return Result.error("未找到该ISBN的记录");
            }

            return Result.success(bookIsbn);
        } catch (Exception e) {
            log.error("查询 ISBN 详情失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 投票验证 ISBN 信息
     */
    @ApiOperation("投票验证 ISBN 信息")
    @PostMapping("/isbn-vote/{id}")
    public Result<String> voteBookIsbn(
            @PathVariable Long id,
            @RequestParam Boolean isCorrect,
            @RequestHeader("Authorization") String token) {
        log.info("投票验证 ISBN 信息: id={}, isCorrect={}", id, isCorrect);

        try {
            Long userId = getUserIdFromToken(token);

            bookIsbnService.voteBookInfo(userId, id, isCorrect);

            return Result.success("投票成功，感谢您的反馈！");
        } catch (Exception e) {
            log.error("投票失败", e);
            return Result.error("投票失败: " + e.getMessage());
        }
    }

    /**
     * 简化的用户ID获取（实际应该从JWT中解析）
     */
    private Long getUserIdFromToken(String token) {
        // TODO: 从JWT token中解析用户ID
        // 简化处理：假设用户ID为1
        return 1L;
    }

    /**
     * 书籍信息 DTO
     */
    public static class BookInfoDTO {
        private String title;
        private String author;
        private String publisher;
        private String publishDate;
        private String isbn;
        private String description;
        private String coverImage;
        private String category;
        private Double originalPrice;

        // Getters and Setters
        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getAuthor() {
            return author;
        }

        public void setAuthor(String author) {
            this.author = author;
        }

        public String getPublisher() {
            return publisher;
        }

        public void setPublisher(String publisher) {
            this.publisher = publisher;
        }

        public String getPublishDate() {
            return publishDate;
        }

        public void setPublishDate(String publishDate) {
            this.publishDate = publishDate;
        }

        public String getIsbn() {
            return isbn;
        }

        public void setIsbn(String isbn) {
            this.isbn = isbn;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getCoverImage() {
            return coverImage;
        }

        public void setCoverImage(String coverImage) {
            this.coverImage = coverImage;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public Double getOriginalPrice() {
            return originalPrice;
        }

        public void setOriginalPrice(Double originalPrice) {
            this.originalPrice = originalPrice;
        }
    }
}
