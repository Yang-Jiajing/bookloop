package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yjj.trade.yjjtradeos.entity.Book;
import yjj.trade.yjjtradeos.entity.BookCourseRelation;
import yjj.trade.yjjtradeos.entity.Course;
import yjj.trade.yjjtradeos.mapper.CourseMapper;
import yjj.trade.yjjtradeos.service.BookCourseRelationService;
import yjj.trade.yjjtradeos.service.BookService;
import yjj.trade.yjjtradeos.service.CourseService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 课程服务实现类
 */
@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    @Autowired
    private BookCourseRelationService bookCourseRelationService;

    @Autowired
    private BookService bookService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Course createCourse(Course course) {
        course.setCreateTime(LocalDateTime.now());
        course.setUpdateTime(LocalDateTime.now());

        // 将ISBN列表转换为逗号分隔的字符串
        if (course.getIsbnArray() != null && !course.getIsbnArray().isEmpty()) {
            course.setIsbnList(String.join(",", course.getIsbnArray()));
        }

        this.save(course);
        return course;
    }

    @Override
    public Course getCourseById(Long courseId) {
        Course course = this.getById(courseId);
        if (course != null) {
            course.convertIsbnListToArray();
        }
        return course;
    }

    @Override
    public List<Course> searchCourses(String keyword) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Course::getCourseName, keyword)
               .or()
               .like(Course::getCourseCode, keyword)
               .orderByDesc(Course::getCreateTime);

        List<Course> courses = this.list(wrapper);
        courses.forEach(Course::convertIsbnListToArray);
        return courses;
    }

    @Override
    public List<Course> getAllCourses() {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Course::getCreateTime);
        List<Course> courses = this.list(wrapper);

        // 统计每个课程关联的书籍数量（ISBN匹配 + 关系表）
        courses.forEach(course -> {
            course.convertIsbnListToArray();
            List<Long> relatedBookIds = getBookIdsByCourseId(course.getId());
            course.setBookCount(relatedBookIds != null ? relatedBookIds.size() : 0);
        });
        return courses;
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Course> pageCourses(Integer page, Integer pageSize, String keyword, String college) {
        // 参数校验
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Course> pageInfo =
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, pageSize);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Course::getCourseName, keyword)
                    .or()
                    .like(Course::getCourseCode, keyword));
        }

        // 学院筛选
        if (college != null && !college.trim().isEmpty()) {
            wrapper.eq(Course::getCollege, college);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(Course::getCreateTime);

        com.baomidou.mybatisplus.core.metadata.IPage<Course> result = this.page(pageInfo, wrapper);

        // 处理ISBN列表和书籍数量（ISBN匹配 + 关系表）
        if (result.getRecords() != null) {
            result.getRecords().forEach(course -> {
                course.convertIsbnListToArray();
                // 使用 getBookIdsByCourseId 方法，同时计算 ISBN 匹配和关系表
                List<Long> relatedBookIds = getBookIdsByCourseId(course.getId());
                course.setBookCount(relatedBookIds != null ? relatedBookIds.size() : 0);
            });
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Course updateCourse(Course course) {
        course.setUpdateTime(LocalDateTime.now());

        // 将ISBN列表转换为逗号分隔的字符串
        if (course.getIsbnArray() != null && !course.getIsbnArray().isEmpty()) {
            course.setIsbnList(String.join(",", course.getIsbnArray()));
        } else {
            course.setIsbnList(null);
        }

        this.updateById(course);
        return course;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCourse(Long courseId) {
        // 删除课程关联
        LambdaQueryWrapper<BookCourseRelation> relationWrapper = new LambdaQueryWrapper<>();
        relationWrapper.eq(BookCourseRelation::getCourseId, courseId);
        bookCourseRelationService.remove(relationWrapper);

        // 删除课程
        return this.removeById(courseId);
    }

    @Override
    public List<Course> getCoursesByIsbn(String isbn) {
        // 查找包含该ISBN的所有课程
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Course::getIsbnList, isbn)
               .orderByDesc(Course::getCreateTime);

        List<Course> courses = this.list(wrapper);
        courses.forEach(Course::convertIsbnListToArray);
        return courses;
    }

    @Override
    public List<Long> getBookIdsByCourseId(Long courseId) {
        Set<Long> allBookIds = new HashSet<>();

        // 方式1：通过 ISBN 匹配获取书籍ID
        Course course = this.getById(courseId);
        if (course != null && course.getIsbnList() != null && !course.getIsbnList().trim().isEmpty()) {
            String[] isbnArray = course.getIsbnList().split(",");
            List<String> isbnList = new ArrayList<>();
            for (String isbn : isbnArray) {
                String trimmedIsbn = isbn.trim();
                if (!trimmedIsbn.isEmpty()) {
                    isbnList.add(trimmedIsbn);
                }
            }

            if (!isbnList.isEmpty()) {
                LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
                wrapper.in(Book::getIsbn, isbnList)
                       .select(Book::getId);

                List<Book> books = bookService.list(wrapper);
                for (Book book : books) {
                    allBookIds.add(book.getId());
                }
            }
        }

        // 方式2：通过 book_course_relation 表获取书籍ID
        List<Long> relationBookIds = bookCourseRelationService.getBookIdsByCourseId(courseId);
        allBookIds.addAll(relationBookIds);

        return new ArrayList<>(allBookIds);
    }
}
