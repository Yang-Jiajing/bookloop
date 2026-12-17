package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import yjj.trade.yjjtradeos.controller.BookInfoController.BookInfoDTO;
import yjj.trade.yjjtradeos.entity.BookIsbn;
import yjj.trade.yjjtradeos.mapper.BookIsbnMapper;
import yjj.trade.yjjtradeos.service.BookInfoService;
import yjj.trade.yjjtradeos.service.JuHeBookService;

import javax.annotation.Resource;
import java.time.format.DateTimeFormatter;

/**
 * 书籍信息服务实现类（混合方案：自建数据库 + 聚合数据API）
 */
@Slf4j
@Service
public class BookInfoServiceImpl implements BookInfoService {

    @Resource
    private BookIsbnMapper bookIsbnMapper;

    @Resource
    private JuHeBookService juHeBookService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public BookInfoDTO getBookInfoByIsbn(String isbn) {
        log.info("开始查询 ISBN: {}", isbn);

        // 1. 优先从自建数据库查询
        BookIsbn bookIsbn = bookIsbnMapper.selectOne(
            new LambdaQueryWrapper<BookIsbn>()
                .eq(BookIsbn::getIsbn, isbn)
                .orderByDesc(BookIsbn::getConfidenceScore)
                .orderByDesc(BookIsbn::getSubmitCount)
                .last("LIMIT 1")
        );

        if (bookIsbn != null && bookIsbn.getTitle() != null) {
            log.info("从自建数据库找到书籍信息: ISBN={}, 书名={}, 置信度={}", isbn, bookIsbn.getTitle(), bookIsbn.getConfidenceScore());

            // 更新使用次数
            bookIsbn.setUsageCount(bookIsbn.getUsageCount() + 1);
            bookIsbnMapper.updateById(bookIsbn);

            // 转换为DTO
            return convertToDTO(bookIsbn);
        }

        // 2. 从聚合数据API获取书名
        log.info("自建数据库中未找到，尝试从聚合数据API获取书名: {}", isbn);
        String title = juHeBookService.getBookTitleByIsbn(isbn);

        if (title != null && !title.isEmpty()) {
            log.info("从聚合数据API获取到书名: {}", title);

            BookInfoDTO dto = new BookInfoDTO();
            dto.setTitle(title);
            dto.setIsbn(isbn);

            return dto;
        }

        log.warn("未找到ISBN {} 对应的书籍信息", isbn);
        return null;
    }

    @Override
    public BookInfoDTO searchBookInfo(String title, String author) {
        log.info("开始搜索书籍信息, 书名: {}, 作者: {}", title, author);

        // 从自建数据库搜索
        LambdaQueryWrapper<BookIsbn> wrapper = new LambdaQueryWrapper<>();
        if (title != null && !title.isEmpty()) {
            wrapper.like(BookIsbn::getTitle, title);
        }
        if (author != null && !author.isEmpty()) {
            wrapper.like(BookIsbn::getAuthor, author);
        }
        wrapper.orderByDesc(BookIsbn::getConfidenceScore)
              .last("LIMIT 1");

        BookIsbn bookIsbn = bookIsbnMapper.selectOne(wrapper);

        if (bookIsbn != null) {
            log.info("从自建数据库找到书籍: {}", bookIsbn.getTitle());
            return convertToDTO(bookIsbn);
        }

        log.warn("未找到匹配的书籍信息");
        return null;
    }

    /**
     * 将 BookIsbn 转换为 BookInfoDTO
     * 注意：不返回描述、封面图片、原价，这些信息由用户自行填写
     */
    private BookInfoDTO convertToDTO(BookIsbn bookIsbn) {
        BookInfoDTO dto = new BookInfoDTO();
        dto.setTitle(bookIsbn.getTitle());
        dto.setAuthor(bookIsbn.getAuthor());
        dto.setPublisher(bookIsbn.getPublisher());
        if (bookIsbn.getPublishDate() != null) {
            dto.setPublishDate(bookIsbn.getPublishDate().format(DATE_FORMATTER));
        }
        dto.setIsbn(bookIsbn.getIsbn());
        dto.setCategory(bookIsbn.getCategory());
        // 不设置 description、coverImage、originalPrice，由用户自行填写
        return dto;
    }
}
