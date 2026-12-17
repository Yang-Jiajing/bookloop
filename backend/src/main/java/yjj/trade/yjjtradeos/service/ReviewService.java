package yjj.trade.yjjtradeos.service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import yjj.trade.yjjtradeos.entity.Review;

/**
 * 评价Service接口
 */
public interface ReviewService extends IService<Review> {

    /**
     * 创建评价
     *
     * @param review 评价信息
     * @return 是否成功
     */
    boolean createReview(Review review);

    /**
     * 获取书籍评价列表
     *
     * @param bookId   书籍ID
     * @param page     当前页
     * @param pageSize 每页大小
     * @return 评价列表
     */
    IPage<Review> getBookReviews(Long bookId, Integer page, Integer pageSize);

    /**
     * 获取我的评价列表
     *
     * @param userId   用户ID
     * @param page     当前页
     * @param pageSize 每页大小
     * @return 评价列表
     */
    IPage<Review> getMyReviews(Long userId, Integer page, Integer pageSize);
}
