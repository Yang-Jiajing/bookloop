package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import yjj.trade.yjjtradeos.controller.BookInfoController;
import yjj.trade.yjjtradeos.entity.BookIsbn;
import yjj.trade.yjjtradeos.entity.BookIsbnSubmission;
import yjj.trade.yjjtradeos.entity.BookIsbnVote;
import yjj.trade.yjjtradeos.mapper.BookIsbnMapper;
import yjj.trade.yjjtradeos.mapper.BookIsbnSubmissionMapper;
import yjj.trade.yjjtradeos.mapper.BookIsbnVoteMapper;
import yjj.trade.yjjtradeos.service.BookIsbnService;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ISBN 书籍信息服务实现类
 */
@Slf4j
@Service
public class BookIsbnServiceImpl implements BookIsbnService {

    @Resource
    private BookIsbnMapper bookIsbnMapper;

    @Resource
    private BookIsbnSubmissionMapper bookIsbnSubmissionMapper;

    @Resource
    private BookIsbnVoteMapper bookIsbnVoteMapper;

    @Override
    public BookIsbn saveOrUpdateBookIsbn(String isbn, String title, String author, String publisher, String publishDate, Long userId) {
        // 检测异常
        boolean hasAnomaly = hasAnomaly(title, author, publisher, publishDate);
        String anomalyReason = getAnomalyReason(title, author, publisher, publishDate);

        // 查询是否已存在该ISBN的记录
        BookIsbn existingBook = bookIsbnMapper.selectOne(
            new LambdaQueryWrapper<BookIsbn>()
                .eq(BookIsbn::getIsbn, isbn)
        );

        if (existingBook == null) {
            // 创建新记录
            BookIsbn bookIsbn = new BookIsbn();
            bookIsbn.setIsbn(isbn);
            bookIsbn.setTitle(title);
            bookIsbn.setAuthor(author);
            bookIsbn.setPublisher(publisher);
            bookIsbn.setPublishDate(publishDate != null ? LocalDate.parse(publishDate) : null);
            bookIsbn.setSubmitCount(1);
            bookIsbn.setVerified(false);
            bookIsbn.setConfidenceScore(
                toDecimalScore(calculateConfidenceScore(1, hasAnomaly, author != null, publisher != null, publishDate != null))
            );
            bookIsbn.setSource("USER");
            bookIsbn.setSubmittedBy(userId);
            bookIsbn.setReviewStatus(hasAnomaly ? "REJECTED" : "PENDING");

            bookIsbnMapper.insert(bookIsbn);
            log.info("创建新的ISBN书籍记录: {}", isbn);
            return bookIsbn;
        } else {
            // 更新现有记录
            existingBook.setSubmitCount(existingBook.getSubmitCount() + 1);
            existingBook.setConfidenceScore(
                toDecimalScore(calculateConfidenceScore(existingBook.getSubmitCount(), hasAnomaly, author != null, publisher != null, publishDate != null))
            );

            // 多用户投票验证
            if (existingBook.getSubmitCount() > 2 && !hasAnomaly) {
                existingBook.setVerified(true);
                existingBook.setReviewStatus("APPROVED");
            }

            // 如果新数据更完整，更新字段
            if (author != null && (existingBook.getAuthor() == null || existingBook.getAuthor().isEmpty())) {
                existingBook.setAuthor(author);
            }
            if (publisher != null && (existingBook.getPublisher() == null || existingBook.getPublisher().isEmpty())) {
                existingBook.setPublisher(publisher);
            }
            if (publishDate != null && existingBook.getPublishDate() == null) {
                existingBook.setPublishDate(LocalDate.parse(publishDate));
            }

            bookIsbnMapper.updateById(existingBook);
            log.info("更新ISBN书籍记录: {}, 提交次数: {}", isbn, existingBook.getSubmitCount());
            return existingBook;
        }
    }

    @Override
    public void saveSubmission(BookIsbnSubmission submission) {
        bookIsbnSubmissionMapper.insert(submission);
        log.info("保存提交记录: ISBN={}, 用户ID={}", submission.getIsbn(), submission.getUserId());
    }

    @Override
    public BookIsbn getBookInfoByIsbn(String isbn) {
        // 查询高置信度的数据
        BookIsbn bookIsbn = bookIsbnMapper.selectOne(
            new LambdaQueryWrapper<BookIsbn>()
                .eq(BookIsbn::getIsbn, isbn)
                .orderByDesc(BookIsbn::getConfidenceScore)
                .orderByDesc(BookIsbn::getSubmitCount)
                .last("LIMIT 1")
        );

        if (bookIsbn != null) {
            // 更新使用次数
            bookIsbn.setUsageCount(bookIsbn.getUsageCount() + 1);
            bookIsbnMapper.updateById(bookIsbn);
        }

        return bookIsbn;
    }

    @Override
    public boolean hasAnomaly(String title, String author, String publisher, String publishDate) {
        // 1. 书名长度检查
        if (title == null || title.length() < 2 || title.length() > 100) {
            return true;
        }

        // 2. 检测占位符或测试数据
        String titleLower = title.toLowerCase();
        if (titleLower.contains("测试") || titleLower.contains("占位符") || titleLower.contains("test") ||
            titleLower.contains("placeholder") || titleLower.contains("示例") || titleLower.contains("sample")) {
            return true;
        }

        // 3. 检查特殊字符
        if (title.matches(".*[<>\"'&].*")) {
            return true;
        }

        // 4. 出版日期检查（不能是未来日期）
        if (publishDate != null) {
            try {
                LocalDate date = LocalDate.parse(publishDate);
                if (date.isAfter(LocalDate.now())) {
                    return true;
                }
            } catch (Exception e) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String getAnomalyReason(String title, String author, String publisher, String publishDate) {
        StringBuilder reason = new StringBuilder();

        // 1. 书名长度检查
        if (title == null || title.length() < 2) {
            reason.append("书名长度不足；");
        } else if (title.length() > 100) {
            reason.append("书名过长；");
        }

        // 2. 检测占位符或测试数据
        String titleLower = title.toLowerCase();
        if (titleLower.contains("测试") || titleLower.contains("占位符") || titleLower.contains("test")) {
            reason.append("书名包含测试数据；");
        }

        // 3. 检查特殊字符
        if (title.matches(".*[<>\"'&].*")) {
            reason.append("书名包含非法字符；");
        }

        // 4. 出版日期检查
        if (publishDate != null) {
            try {
                LocalDate date = LocalDate.parse(publishDate);
                if (date.isAfter(LocalDate.now())) {
                    reason.append("出版日期不能是未来日期；");
                }
            } catch (Exception e) {
                reason.append("出版日期格式错误；");
            }
        }

        return reason.length() > 0 ? reason.toString() : null;
    }

    @Override
    public int calculateConfidenceScore(int submitCount, boolean hasAnomaly, boolean hasAuthor, boolean hasPublisher, boolean hasPublishDate) {
        // 基础分数：50分（来自聚合数据API的书名）+ 50分（用户提交的信息）
        int score = 100;

        // 加分项
        score += (submitCount - 1) * 10;  // 每多一个用户提交 +10分
        if (!hasAnomaly) {
            score += 10;  // 无异常 +10分
        }
        if (hasAuthor) {
            score += 5;   // 有作者 +5分
        }
        if (hasPublisher) {
            score += 5;   // 有出版社 +5分
        }
        if (hasPublishDate) {
            score += 5;   // 有出版日期 +5分
        }

        // 减分项
        if (hasAnomaly) {
            score -= 20;  // 有异常 -20分
        }

        // 确保分数在0-200之间
        return Math.max(0, Math.min(200, score));
    }

    /**
     * 将整数分数转换为 BigDecimal
     */
    private BigDecimal toDecimalScore(int score) {
        return BigDecimal.valueOf(score);
    }

    @Override
    public void submitBookInfo(Long userId, Object bookInfo) {
        log.info("开始提交ISBN书籍信息, userId={}", userId);

        // 将 Object 转换为 BookInfoDTO
        BookInfoController.BookInfoDTO dto = (BookInfoController.BookInfoDTO) bookInfo;

        log.info("ISBN信息: ISBN={}, 书名={}, 作者={}, 出版社={}", dto.getIsbn(), dto.getTitle(), dto.getAuthor(), dto.getPublisher());

        // 处理 publishDate，避免空字符串导致解析异常
        String publishDate = dto.getPublishDate();
        if (publishDate != null && publishDate.trim().isEmpty()) {
            publishDate = null;
        }

        // 保存或更新ISBN信息
        BookIsbn bookIsbn = saveOrUpdateBookIsbn(
            dto.getIsbn(),
            dto.getTitle(),
            dto.getAuthor(),
            dto.getPublisher(),
            publishDate,
            userId
        );

        log.info("saveOrUpdateBookIsbn返回: id={}, confidenceScore={}", bookIsbn.getId(), bookIsbn.getConfidenceScore());

        // 更新分类字段
        if (dto.getCategory() != null && !dto.getCategory().trim().isEmpty()) {
            bookIsbn.setCategory(dto.getCategory());
            bookIsbnMapper.updateById(bookIsbn);
        }

        log.info("更新ISBN信息完成: id={}", bookIsbn.getId());

        // 保存提交记录（只保存固定信息：ISBN、书名、作者、出版社、出版日期、分类）
        BookIsbnSubmission submission = new BookIsbnSubmission();
        submission.setBookIsbnId(bookIsbn.getId());
        submission.setIsbn(dto.getIsbn());
        submission.setTitle(dto.getTitle());
        submission.setAuthor(dto.getAuthor());
        submission.setPublisher(dto.getPublisher());
        submission.setPublishDate(publishDate != null ? LocalDate.parse(publishDate) : null);
        submission.setCategory(dto.getCategory());
        submission.setUserId(userId);

        saveSubmission(submission);

        log.info("用户 {} 提交ISBN书籍信息成功: ISBN={}, 书名={}", userId, dto.getIsbn(), dto.getTitle());
    }

    @Override
    public BookIsbn getBookIsbnDetail(String isbn) {
        return bookIsbnMapper.selectOne(
            new LambdaQueryWrapper<BookIsbn>()
                .eq(BookIsbn::getIsbn, isbn)
                .orderByDesc(BookIsbn::getConfidenceScore)
                .last("LIMIT 1")
        );
    }

    @Override
    public void voteBookInfo(Long userId, Long bookIsbnId, Boolean isCorrect) {
        // 检查是否已经投过票
        Long existingVote = bookIsbnVoteMapper.selectCount(
            new LambdaQueryWrapper<BookIsbnVote>()
                .eq(BookIsbnVote::getUserId, userId)
                .eq(BookIsbnVote::getBookIsbnId, bookIsbnId)
        );

        if (existingVote > 0) {
            throw new IllegalArgumentException("您已经投过票了");
        }

        // 保存投票记录
        BookIsbnVote vote = new BookIsbnVote();
        vote.setUserId(userId);
        vote.setBookIsbnId(bookIsbnId);
        vote.setIsCorrect(isCorrect);
        bookIsbnVoteMapper.insert(vote);

        // 更新ISBN记录的投票数
        BookIsbn bookIsbn = bookIsbnMapper.selectById(bookIsbnId);
        if (bookIsbn != null) {
            if (isCorrect) {
                bookIsbn.setPositiveVotes(bookIsbn.getPositiveVotes() + 1);
            } else {
                bookIsbn.setNegativeVotes(bookIsbn.getNegativeVotes() + 1);
            }

            // 更新置信度分数
            int totalVotes = bookIsbn.getPositiveVotes() + bookIsbn.getNegativeVotes();
            double positiveRatio = totalVotes > 0 ? (double) bookIsbn.getPositiveVotes() / totalVotes : 0;
            int newScore = (int) (positiveRatio * 100);

            bookIsbn.setConfidenceScore(toDecimalScore(newScore));
            bookIsbn.setLastVerifiedAt(java.time.LocalDateTime.now());

            // 如果正面投票数达到3个，标记为已验证
            if (bookIsbn.getPositiveVotes() >= 3) {
                bookIsbn.setVerified(true);
                bookIsbn.setReviewStatus("APPROVED");
            }

            bookIsbnMapper.updateById(bookIsbn);
        }

        log.info("用户 {} 对ISBN记录 {} 投票: {}", userId, bookIsbnId, isCorrect);
    }
}
