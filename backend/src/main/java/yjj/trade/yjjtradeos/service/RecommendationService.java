package yjj.trade.yjjtradeos.service;
import yjj.trade.yjjtradeos.entity.Book;

import java.util.List;

/**
 * 推荐服务接口
 * 基于用户行为（浏览、购买）实现个性化书籍推荐
 */
public interface RecommendationService {

    /**
     * 获取个性化推荐书籍列表
     * 基于用户浏览和购买行为，按照三层梯队策略进行推荐：
     * - 第一梯队：用户兴趣分高的书籍本身（直接推荐同类书籍）
     * - 第二梯队：与第一梯队书籍关联的课程的书籍
     * - 第三梯队：属于相同学院的课程的书籍
     *
     * @param userId 用户ID
     * @param limit 返回数量限制
     * @return 推荐书籍列表，按推荐分数降序排序
     */
    List<Book> getPersonalizedRecommendations(Long userId, Integer limit);

    /**
     * 记录用户浏览行为
     * @param userId 用户ID
     * @param bookId 书籍ID
     */
    void recordBookView(Long userId, Long bookId);
}
