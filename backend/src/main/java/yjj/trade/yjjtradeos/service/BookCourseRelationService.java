package yjj.trade.yjjtradeos.service;
import com.baomidou.mybatisplus.extension.service.IService;
import yjj.trade.yjjtradeos.entity.BookCourseRelation;

import java.util.List;

/**
 * 书籍-课程关联服务接口
 */
public interface BookCourseRelationService extends IService<BookCourseRelation> {

    /**
     * 添加书籍-课程关联
     * @param bookId 书籍ID
     * @param courseId 课程ID
     * @return 关联记录
     */
    BookCourseRelation addRelation(Long bookId, Long courseId);

    /**
     * 移除书籍-课程关联
     * @param bookId 书籍ID
     * @param courseId 课程ID
     * @return 是否成功
     */
    boolean removeRelation(Long bookId, Long courseId);

    /**
     * 根据书籍ID获取关联的课程ID列表
     * @param bookId 书籍ID
     * @return 课程ID列表
     */
    List<Long> getCourseIdsByBookId(Long bookId);

    /**
     * 根据课程ID获取关联的书籍ID列表
     * @param courseId 课程ID
     * @return 书籍ID列表
     */
    List<Long> getBookIdsByCourseId(Long courseId);

    /**
     * 批量添加书籍-课程关联
     * @param bookId 书籍ID
     * @param courseIds 课程ID列表
     * @return 是否成功
     */
    boolean batchAddRelations(Long bookId, List<Long> courseIds);
}
