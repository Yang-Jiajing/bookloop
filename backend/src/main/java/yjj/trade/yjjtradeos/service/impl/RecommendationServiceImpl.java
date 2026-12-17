package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import yjj.trade.yjjtradeos.entity.Book;
import yjj.trade.yjjtradeos.entity.BookCourseRelation;
import yjj.trade.yjjtradeos.entity.BookView;
import yjj.trade.yjjtradeos.entity.Course;
import yjj.trade.yjjtradeos.mapper.BookCourseRelationMapper;
import yjj.trade.yjjtradeos.mapper.BookMapper;
import yjj.trade.yjjtradeos.mapper.BookViewMapper;
import yjj.trade.yjjtradeos.mapper.CourseMapper;
import yjj.trade.yjjtradeos.service.RecommendationService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐服务实现类
 * 实现基于用户行为的个性化推荐算法
 */
@Slf4j
@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Autowired
    private BookViewMapper bookViewMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private BookCourseRelationMapper bookCourseRelationMapper;

    @Autowired
    private CourseMapper courseMapper;

    // 浏览权重系数
    private static final double VIEW_WEIGHT = 1.0;
    // 购买权重系数
    private static final double PURCHASE_WEIGHT = 5.0;
    // 第二梯队权重系数
    private static final double TIER2_WEIGHT = 0.7;
    // 第三梯队权重系数
    private static final double TIER3_WEIGHT = 0.4;

    @Override
    public List<Book> getPersonalizedRecommendations(Long userId, Integer limit) {
        log.info("开始为用户 {} 生成个性化推荐，返回数量限制：{}", userId, limit);

        // 第一步：获取用户行为数据
        Map<Long, Double> userInterestScores = calculateUserInterestScores(userId);
        
        if (userInterestScores.isEmpty()) {
            log.info("用户 {} 暂无浏览和购买记录，返回热门书籍推荐", userId);
            return getHotBooks(limit);
        }

        // 第二步：获取用户已购买和浏览的书籍ID
        Set<Long> userBookIds = getUserBookIds(userId);
        log.info("用户 {} 已互动的书籍数量：{}", userId, userBookIds.size());

        // 第三步：计算三层梯队的推荐分数
        Map<Long, Double> tier1Recommendations = calculateTier1Recommendations(userInterestScores, userBookIds);
        Map<Long, Double> tier2Recommendations = calculateTier2Recommendations(tier1Recommendations, userBookIds);
        Map<Long, Double> tier3Recommendations = calculateTier3Recommendations(tier1Recommendations, tier2Recommendations, userBookIds);

        // 第四步：合并推荐并排序
        Map<Long, Double> allRecommendations = new HashMap<>();
        allRecommendations.putAll(tier1Recommendations);
        tier2Recommendations.forEach((bookId, score) -> 
            allRecommendations.merge(bookId, score, Double::max));
        tier3Recommendations.forEach((bookId, score) -> 
            allRecommendations.merge(bookId, score, Double::max));

        log.info("推荐计算完成 - 第一梯队：{}, 第二梯队：{}, 第三梯队：{}, 总计：{}", 
            tier1Recommendations.size(), tier2Recommendations.size(), tier3Recommendations.size(), allRecommendations.size());

        // 第五步：排序并返回推荐书籍
        List<Long> recommendedBookIds = allRecommendations.entrySet().stream()
            .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
            .map(Map.Entry::getKey)
            .limit(limit)
            .collect(Collectors.toList());

        // 如果没有推荐结果，返回热门书籍
        if (recommendedBookIds.isEmpty()) {
            log.info("用户 {} 的三层梯队推荐结果为空，返回热门书籍", userId);
            return getHotBooks(limit);
        }

        List<Book> recommendedBooks = bookMapper.selectBatchIds(recommendedBookIds);
        
        // 设置推荐分数（用于前端显示或排序）
        Map<Long, Double> finalScores = allRecommendations;
        recommendedBooks.forEach(book -> {
            Double score = finalScores.get(book.getId());
            if (score != null) {
                // 可以在这里设置一个临时的推荐分数字段，或者使用其他方式传递
                log.debug("书籍 {} 推荐分数：{}", book.getBookName(), score);
            }
        });

        log.info("成功为用户 {} 生成 {} 本推荐书籍", userId, recommendedBooks.size());
        return recommendedBooks;
    }

    @Override
    public void recordBookView(Long userId, Long bookId) {
        try {
            bookViewMapper.incrementViewCount(userId, bookId);
            log.debug("记录用户 {} 浏览书籍 {}", userId, bookId);
        } catch (Exception e) {
            log.error("记录浏览行为失败：userId={}, bookId={}", userId, bookId, e);
        }
    }

    /**
     * 计算用户兴趣分数
     * @param userId 用户ID
     * @return 书籍ID到兴趣分数的映射
     */
    private Map<Long, Double> calculateUserInterestScores(Long userId) {
        Map<Long, Double> interestScores = new HashMap<>();

        // 获取浏览记录
        List<Map<String, Object>> viewRecords = bookViewMapper.getUserViewBooks(userId);
        for (Map<String, Object> record : viewRecords) {
            Long bookId = ((Number) record.get("book_id")).longValue();
            Integer viewCount = ((Number) record.get("view_count")).intValue();
            double score = viewCount * VIEW_WEIGHT;
            interestScores.put(bookId, interestScores.getOrDefault(bookId, 0.0) + score);
        }

        // 获取购买记录
        List<Long> purchasedBooks = bookViewMapper.getUserPurchasedBooks(userId);
        Map<Long, Integer> purchaseCountMap = new HashMap<>();
        for (Long bookId : purchasedBooks) {
            purchaseCountMap.put(bookId, purchaseCountMap.getOrDefault(bookId, 0) + 1);
        }
        
        for (Map.Entry<Long, Integer> entry : purchaseCountMap.entrySet()) {
            Long bookId = entry.getKey();
            Integer count = entry.getValue();
            double score = count * PURCHASE_WEIGHT;
            interestScores.put(bookId, interestScores.getOrDefault(bookId, 0.0) + score);
        }

        return interestScores;
    }

    /**
     * 计算第一梯队推荐（用户兴趣分高的书籍本身）
     * 这里我们实际是推荐"相似书籍"，而不是重复推荐同一本书
     */
    private Map<Long, Double> calculateTier1Recommendations(
            Map<Long, Double> userInterestScores, 
            Set<Long> userBookIds) {
        
        Map<Long, Double> recommendations = new HashMap<>();
        
        // 如果用户兴趣分数为空，直接返回空
        if (userInterestScores == null || userInterestScores.isEmpty()) {
            return recommendations;
        }
        
        // 对于用户兴趣分高的书籍，找到关联的课程
        // 然后找到这些课程下的其他书籍
        List<Long> topBookIds = userInterestScores.entrySet().stream()
            .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
            .limit(5) // 取前5本兴趣分最高的书籍
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());

        // 如果没有找到书籍，直接返回空
        if (topBookIds.isEmpty()) {
            return recommendations;
        }

        for (Long bookId : topBookIds) {
            // 找到这本书关联的课程
            List<BookCourseRelation> relations = bookCourseRelationMapper.selectList(
                new LambdaQueryWrapper<BookCourseRelation>()
                    .eq(BookCourseRelation::getBookId, bookId)
            );

            for (BookCourseRelation relation : relations) {
                Long courseId = relation.getCourseId();
                
                // 找到这门课程下的其他书籍
                List<BookCourseRelation> courseBooks = bookCourseRelationMapper.selectList(
                    new LambdaQueryWrapper<BookCourseRelation>()
                        .eq(BookCourseRelation::getCourseId, courseId)
                );

                for (BookCourseRelation courseBook : courseBooks) {
                    Long relatedBookId = courseBook.getBookId();
                    // 排除用户已互动的书籍
                    if (!userBookIds.contains(relatedBookId)) {
                        double originalScore = userInterestScores.get(bookId);
                        double recommendScore = originalScore * TIER2_WEIGHT;
                        recommendations.put(relatedBookId, recommendScore);
                    }
                }
            }
        }

        return recommendations;
    }

    /**
     * 计算第二梯队推荐（相同学院的其他课程的书籍）
     */
    private Map<Long, Double> calculateTier2Recommendations(
            Map<Long, Double> tier1Scores,
            Set<Long> userBookIds) {
        
        Map<Long, Double> recommendations = new HashMap<>();
        
        // 如果第一梯队没有推荐，直接返回空
        if (tier1Scores == null || tier1Scores.isEmpty()) {
            return recommendations;
        }
        
        // 找到第一梯队书籍所属的学院
        List<Long> tier1BookIds = new ArrayList<>(tier1Scores.keySet());
        
        // 如果没有第一梯队书籍，直接返回空
        if (tier1BookIds.isEmpty()) {
            return recommendations;
        }
        
        List<BookCourseRelation> tier1Relations = bookCourseRelationMapper.selectList(
            new LambdaQueryWrapper<BookCourseRelation>()
                .in(BookCourseRelation::getBookId, tier1BookIds)
        );

        if (tier1Relations.isEmpty()) {
            return recommendations;
        }

        Set<Long> tier1CourseIds = tier1Relations.stream()
            .map(BookCourseRelation::getCourseId)
            .collect(Collectors.toSet());

        // 找到这些课程的学院
        List<Course> courses = courseMapper.selectBatchIds(tier1CourseIds);
        Set<String> colleges = courses.stream()
            .map(Course::getCollege)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        // 找到这些学院的所有课程
        if (!colleges.isEmpty()) {
            List<Course> collegeCourses = courseMapper.selectList(
                new LambdaQueryWrapper<Course>()
                    .in(Course::getCollege, colleges)
            );

            Set<Long> collegeCourseIds = collegeCourses.stream()
                .map(Course::getId)
                .collect(Collectors.toSet());

            // 排除第一梯队书籍关联的课程（因为这些书籍已经在第一梯队推荐了）
            collegeCourseIds.removeAll(tier1CourseIds);

            // 找到这些学院课程的所有书籍
            if (!collegeCourseIds.isEmpty()) {
                List<BookCourseRelation> collegeBookRelations = bookCourseRelationMapper.selectList(
                    new LambdaQueryWrapper<BookCourseRelation>()
                        .in(BookCourseRelation::getCourseId, collegeCourseIds)
                );

                for (BookCourseRelation relation : collegeBookRelations) {
                    Long bookId = relation.getBookId();
                    // 排除用户已互动的书籍和第一梯队的书籍
                    if (!userBookIds.contains(bookId) && !tier1Scores.containsKey(bookId)) {
                        double avgScore = tier1Scores.values().stream().mapToDouble(d -> d).average().orElse(0.0) * TIER2_WEIGHT;
                        recommendations.put(bookId, avgScore);
                    }
                }
            }
        }

        return recommendations;
    }

    /**
     * 计算第三梯队推荐（降级为热门书籍）
     */
    private Map<Long, Double> calculateTier3Recommendations(
            Map<Long, Double> tier1Scores,
            Map<Long, Double> tier2Scores,
            Set<Long> userBookIds) {
        
        Map<Long, Double> recommendations = new HashMap<>();
        
        // 获取热门书籍
        List<Book> hotBooks = getHotBooks(100); // 获取前100本热门书籍
        
        // 如果没有热门书籍，直接返回空
        if (hotBooks == null || hotBooks.isEmpty()) {
            return recommendations;
        }
        
        for (Book book : hotBooks) {
            Long bookId = book.getId();
            // 排除用户已互动的书籍和第一、二梯队的书籍
            if (!userBookIds.contains(bookId) && !tier1Scores.containsKey(bookId) && !tier2Scores.containsKey(bookId)) {
                // 热门书籍的推荐分数基于浏览次数
                double recommendScore = book.getViewCount() * 0.1;
                recommendations.put(bookId, recommendScore);
            }
        }

        return recommendations;
    }

    /**
     * 获取用户已互动的书籍ID（浏览+购买）
     */
    private Set<Long> getUserBookIds(Long userId) {
        Set<Long> bookIds = new HashSet<>();

        // 浏览的书籍
        List<Map<String, Object>> viewRecords = bookViewMapper.getUserViewBooks(userId);
        for (Map<String, Object> record : viewRecords) {
            bookIds.add(((Number) record.get("book_id")).longValue());
        }

        // 购买的书籍
        List<Long> purchasedBooks = bookViewMapper.getUserPurchasedBooks(userId);
        bookIds.addAll(purchasedBooks);

        return bookIds;
    }

    /**
     * 获取热门书籍（当用户没有行为记录时的降级方案）
     */
    private List<Book> getHotBooks(Integer limit) {
        return bookMapper.selectList(
            new LambdaQueryWrapper<Book>()
                .eq(Book::getStatus, "AVAILABLE")
                .orderByDesc(Book::getViewCount)
                .last("LIMIT " + limit)
        );
    }
}
