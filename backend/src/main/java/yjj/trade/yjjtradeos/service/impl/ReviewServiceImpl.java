package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import yjj.trade.yjjtradeos.common.BusinessException;
import yjj.trade.yjjtradeos.common.ResultCode;
import yjj.trade.yjjtradeos.entity.Order;
import yjj.trade.yjjtradeos.entity.Review;
import yjj.trade.yjjtradeos.mapper.ReviewMapper;
import yjj.trade.yjjtradeos.service.OrderService;
import yjj.trade.yjjtradeos.service.ReviewService;
import yjj.trade.yjjtradeos.service.UserService;

/**
 * 评价Service实现类
 */
@Slf4j
@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    private final OrderService orderService;
    private final UserService userService;

    public ReviewServiceImpl(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @Override
    public boolean createReview(Review review) {
        // 检查是否已评价
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getOrderId, review.getOrderId());
        wrapper.eq(Review::getReviewerId, review.getReviewerId());
        if (count(wrapper) > 0) {
            throw new BusinessException(ResultCode.REVIEW_ALREADY_EXIST);
        }

        // 从订单中获取书籍ID和卖家ID
        Order order = orderService.getById(review.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (order.getBookId() != null) {
            review.setBookId(order.getBookId());
        }

        // 设置被评价者ID（卖家）
        review.setReviewedId(order.getSellerId());

        // 处理 images 字段，确保是有效的 JSON 格式
        String images = review.getImages();
        if (images != null && !images.isEmpty()) {
            // 如果 images 不是 JSON 格式，转换为 JSON 字符串
            if (!images.startsWith("[") && !images.startsWith("\"")) {
                // 单个 URL 转换为 JSON 字符串格式
                review.setImages("\"" + images + "\"");
            }
        } else {
            review.setImages(null);
        }

        // 保存评价
        boolean success = save(review);

        // 根据评分调整卖家信誉分
        if (success && review.getRating() != null) {
            Integer creditDelta = calculateCreditDelta(review.getRating());
            userService.updateCreditScore(order.getSellerId(), creditDelta);
            log.info("订单 {} 评价完成，卖家 {} 信誉分变化: {}", review.getOrderId(), order.getSellerId(), creditDelta);
        }

        return success;
    }

    /**
     * 根据评分计算信誉分变化值
     *
     * @param rating 评分（1-5星）
     * @return 信誉分变化值
     */
    private Integer calculateCreditDelta(Integer rating) {
        if (rating == null) {
            return 0;
        }
        switch (rating) {
            case 5:
                return 5;  // 5星评价：+5分
            case 4:
                return 3;  // 4星评价：+3分
            case 3:
                return 0;  // 3星评价：不变
            case 2:
                return -3; // 2星评价：-3分
            case 1:
                return -5; // 1星评价：-5分
            default:
                return 0;
        }
    }

    @Override
    public IPage<Review> getBookReviews(Long bookId, Integer page, Integer pageSize) {
        Page<Review> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getBookId, bookId);
        wrapper.orderByDesc(Review::getCreateTime);
        return page(pageInfo, wrapper);
    }

    @Override
    public IPage<Review> getMyReviews(Long userId, Integer page, Integer pageSize) {
        Page<Review> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getReviewerId, userId);
        wrapper.orderByDesc(Review::getCreateTime);
        return page(pageInfo, wrapper);
    }
}
