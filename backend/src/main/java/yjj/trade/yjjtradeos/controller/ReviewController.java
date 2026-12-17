package yjj.trade.yjjtradeos.controller;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.entity.Review;
import yjj.trade.yjjtradeos.service.ReviewService;

import javax.servlet.http.HttpServletRequest;

/**
 * 评价控制器
 */
@Slf4j
@Api(tags = "评价管理")
@RestController
@RequestMapping("/review")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * 创建评价
     */
    @ApiOperation("创建评价")
    @PostMapping("/create")
    public Result<Void> createReview(HttpServletRequest request, @RequestBody Review review) {
        Long userId = (Long) request.getAttribute("userId");
        review.setReviewerId(userId);
        reviewService.createReview(review);
        return Result.success();
    }

    /**
     * 获取书籍评价列表
     */
    @ApiOperation("获取书籍评价列表")
    @GetMapping("/bookReviews")
    public Result<IPage<Review>> getBookReviews(@RequestParam Long bookId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<Review> reviews = reviewService.getBookReviews(bookId, page, pageSize);
        return Result.success(reviews);
    }

    /**
     * 获取我的评价列表
     */
    @ApiOperation("获取我的评价列表")
    @GetMapping("/myReviews")
    public Result<IPage<Review>> getMyReviews(HttpServletRequest request, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<Review> reviews = reviewService.getMyReviews(userId, page, pageSize);
        return Result.success(reviews);
    }
}
