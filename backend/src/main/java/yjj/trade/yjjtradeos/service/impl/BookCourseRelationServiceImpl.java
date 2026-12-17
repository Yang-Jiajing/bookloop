package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import yjj.trade.yjjtradeos.entity.BookCourseRelation;
import yjj.trade.yjjtradeos.mapper.BookCourseRelationMapper;
import yjj.trade.yjjtradeos.service.BookCourseRelationService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 书籍-课程关联服务实现类
 */
@Service
public class BookCourseRelationServiceImpl extends ServiceImpl<BookCourseRelationMapper, BookCourseRelation>
        implements BookCourseRelationService {

    @Override
    public BookCourseRelation addRelation(Long bookId, Long courseId) {
        // 检查是否已存在关联
        LambdaQueryWrapper<BookCourseRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookCourseRelation::getBookId, bookId)
               .eq(BookCourseRelation::getCourseId, courseId);
        BookCourseRelation existing = this.getOne(wrapper);

        if (existing != null) {
            return existing;
        }

        // 创建新关联
        BookCourseRelation relation = new BookCourseRelation();
        relation.setBookId(bookId);
        relation.setCourseId(courseId);
        relation.setCreateTime(LocalDateTime.now());
        this.save(relation);
        return relation;
    }

    @Override
    public boolean removeRelation(Long bookId, Long courseId) {
        LambdaQueryWrapper<BookCourseRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookCourseRelation::getBookId, bookId)
               .eq(BookCourseRelation::getCourseId, courseId);
        return this.remove(wrapper);
    }

    @Override
    public List<Long> getCourseIdsByBookId(Long bookId) {
        LambdaQueryWrapper<BookCourseRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookCourseRelation::getBookId, bookId);
        wrapper.select(BookCourseRelation::getCourseId);
        List<BookCourseRelation> relations = this.list(wrapper);
        List<Long> courseIds = new ArrayList<>();
        for (BookCourseRelation relation : relations) {
            courseIds.add(relation.getCourseId());
        }
        return courseIds;
    }

    @Override
    public List<Long> getBookIdsByCourseId(Long courseId) {
        LambdaQueryWrapper<BookCourseRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookCourseRelation::getCourseId, courseId);
        wrapper.select(BookCourseRelation::getBookId);
        List<BookCourseRelation> relations = this.list(wrapper);
        List<Long> bookIds = new ArrayList<>();
        for (BookCourseRelation relation : relations) {
            bookIds.add(relation.getBookId());
        }
        return bookIds;
    }

    @Override
    public boolean batchAddRelations(Long bookId, List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) {
            return true;
        }

        LocalDateTime now = LocalDateTime.now();
        for (Long courseId : courseIds) {
            // 检查是否已存在
            LambdaQueryWrapper<BookCourseRelation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BookCourseRelation::getBookId, bookId)
                   .eq(BookCourseRelation::getCourseId, courseId);
            if (this.count(wrapper) == 0) {
                BookCourseRelation relation = new BookCourseRelation();
                relation.setBookId(bookId);
                relation.setCourseId(courseId);
                relation.setCreateTime(now);
                this.save(relation);
            }
        }
        return true;
    }
}
