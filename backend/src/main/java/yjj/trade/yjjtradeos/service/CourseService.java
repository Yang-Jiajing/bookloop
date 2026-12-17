package yjj.trade.yjjtradeos.service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import yjj.trade.yjjtradeos.entity.Course;

import java.util.List;

/**
 * 课程服务接口
 */
public interface CourseService extends IService<Course> {

    /**
     * 创建课程（管理员）
     * @param course 课程信息
     * @return 创建的课程
     */
    Course createCourse(Course course);

    /**
     * 根据课程ID获取课程
     * @param courseId 课程ID
     * @return 课程信息
     */
    Course getCourseById(Long courseId);

    /**
     * 搜索课程（按课程名称或课程代码）
     * @param keyword 关键词
     * @return 课程列表
     */
    List<Course> searchCourses(String keyword);

    /**
     * 获取所有课程列表
     * @return 课程列表
     */
    List<Course> getAllCourses();

    /**
     * 分页查询课程列表（管理员）
     * @param page 页码
     * @param pageSize 每页大小
     * @param keyword 关键词
     * @param college 学院
     * @return 分页结果
     */
    IPage<Course> pageCourses(Integer page, Integer pageSize, String keyword, String college);

    /**
     * 更新课程（管理员）
     * @param course 课程信息
     * @return 更新后的课程
     */
    Course updateCourse(Course course);

    /**
     * 删除课程（管理员）
     * @param courseId 课程ID
     * @return 是否成功
     */
    boolean deleteCourse(Long courseId);

    /**
     * 根据ISBN获取关联的课程列表
     * @param isbn ISBN
     * @return 课程列表
     */
    List<Course> getCoursesByIsbn(String isbn);

    /**
     * 根据课程ID获取书籍ID列表
     * @param courseId 课程ID
     * @return 书籍ID列表
     */
    List<Long> getBookIdsByCourseId(Long courseId);
}
