package yjj.trade.yjjtradeos.controller;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.dto.BookQueryDTO;
import yjj.trade.yjjtradeos.entity.Book;
import yjj.trade.yjjtradeos.service.BookService;
import yjj.trade.yjjtradeos.service.RecommendationService;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 书籍控制器
 */
@Slf4j
@Api(tags = "书籍管理")
@RestController
@RequestMapping("/book")
public class BookController {

    private final BookService bookService;
    private final RecommendationService recommendationService;

    public BookController(BookService bookService, RecommendationService recommendationService) {
        this.bookService = bookService;
        this.recommendationService = recommendationService;
    }

    /**
     * 发布书籍
     */
    @ApiOperation("发布书籍")
    @PostMapping("/publish")
    public Result<Book> publishBook(HttpServletRequest request, @RequestBody Book book) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            book.setSellerId(userId);
            Book publishedBook = bookService.publishBook(book);
            return Result.success(publishedBook);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新书籍信息
     */
    @ApiOperation("更新书籍信息")
    @PutMapping("/update")
    public Result<Void> updateBook(HttpServletRequest request, @RequestBody Book book) {
        Long userId = (Long) request.getAttribute("userId");
        book.setSellerId(userId);
        bookService.updateBook(book);
        return Result.success();
    }

    /**
     * 下架书籍
     */
    @ApiOperation("下架书籍")
    @DeleteMapping("/offShelf/{bookId}")
    public Result<Void> offShelfBook(HttpServletRequest request, @PathVariable Long bookId) {
        Long userId = (Long) request.getAttribute("userId");
        bookService.offShelfBook(bookId, userId);
        return Result.success();
    }

    /**
     * 上架书籍
     */
    @ApiOperation("上架书籍")
    @PostMapping("/onShelf/{bookId}")
    public Result<Void> onShelfBook(HttpServletRequest request, @PathVariable Long bookId) {
        Long userId = (Long) request.getAttribute("userId");
        bookService.onShelfBook(bookId, userId);
        return Result.success();
    }

    /**
     * 分页查询书籍列表
     */
    @ApiOperation("分页查询书籍列表")
    @GetMapping("/list")
    public Result<IPage<Book>> pageBooks(@Validated BookQueryDTO queryDTO) {
        IPage<Book> page = bookService.pageBooks(queryDTO.getPage(), queryDTO.getPageSize(), queryDTO.getKeyword(), queryDTO.getCategory(), queryDTO.getBookIds());
        return Result.success(page);
    }

    /**
     * 获取书籍详情
     */
    @ApiOperation("获取书籍详情")
    @GetMapping("/detail/{bookId}")
    public Result<Book> getBookDetail(HttpServletRequest request, @PathVariable Long bookId) {
        Book book = bookService.getBookDetail(bookId);

        // 记录用户浏览行为（异步）
        Long userId = (Long) request.getAttribute("userId");
        if (userId != null && book != null) {
            try {
                recommendationService.recordBookView(userId, bookId);
            } catch (Exception e) {
                log.error("记录浏览行为失败: userId={}, bookId={}", userId, bookId, e);
            }
        }

        return Result.success(book);
    }

    /**
     * 获取我的书籍列表
     */
    @ApiOperation("获取我的书籍列表")
    @GetMapping("/myBooks")
    public Result<IPage<Book>> getMyBooks(HttpServletRequest request, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<Book> books = bookService.getMyBooks(userId, page, pageSize);
        return Result.success(books);
    }

    /**
     * 补货
     */
    @ApiOperation("补货")
    @PostMapping("/restock/{bookId}")
    public Result<Void> restockBook(HttpServletRequest request, @PathVariable Long bookId, @RequestParam Integer stock) {
        Long userId = (Long) request.getAttribute("userId");
        bookService.restockBook(bookId, userId, stock);
        return Result.success();
    }

    /**
     * 删除书籍
     */
    @ApiOperation("删除书籍")
    @DeleteMapping("/delete/{bookId}")
    public Result<Void> deleteBook(HttpServletRequest request, @PathVariable Long bookId) {
        Long userId = (Long) request.getAttribute("userId");
        bookService.deleteBook(bookId, userId);
        return Result.success();
    }

    /**
     * 获取个性化推荐书籍列表
     * 基于用户浏览和购买行为，按照三层梯队策略进行推荐
     */
    @ApiOperation("获取个性化推荐书籍列表")
    @GetMapping("/recommendations")
    public Result<List<Book>> getRecommendations(HttpServletRequest request, @RequestParam(defaultValue = "10") Integer limit) {
        Long userId = (Long) request.getAttribute("userId");
        log.info("获取用户 {} 的个性化推荐书籍，数量限制：{}", userId, limit);
        
        List<Book> recommendations = recommendationService.getPersonalizedRecommendations(userId, limit);
        return Result.success(recommendations);
    }

    /**
     * 记录用户浏览行为
     * 当用户查看书籍详情时自动调用，用于个性化推荐
     */
    @ApiOperation("记录用户浏览行为")
    @PostMapping("/view/{bookId}")
    public Result<Void> recordView(HttpServletRequest request, @PathVariable Long bookId) {
        Long userId = (Long) request.getAttribute("userId");
        recommendationService.recordBookView(userId, bookId);
        return Result.success();
    }
}
