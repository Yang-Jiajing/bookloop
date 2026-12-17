package yjj.trade.yjjtradeos.controller;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.entity.Course;
import yjj.trade.yjjtradeos.service.BookCourseRelationService;
import yjj.trade.yjjtradeos.service.CourseService;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 课程控制器
 */
@Api(tags = "课程管理")
@RestController
@RequestMapping("/course")
@CrossOrigin
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private BookCourseRelationService bookCourseRelationService;

    /**
     * 创建课程（管理员）
     */
    @ApiOperation("创建课程")
    @PostMapping("/create")
    public Result<Course> createCourse(@RequestBody Course course) {
        try {
            Course created = courseService.createCourse(course);
            return Result.success(created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取课程详情
     */
    @ApiOperation("获取课程详情")
    @GetMapping("/get/{id}")
    public Result<Course> getCourseById(@PathVariable Long id) {
        try {
            Course course = courseService.getCourseById(id);
            if (course == null) {
                return Result.error("课程不存在");
            }
            return Result.success(course);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 搜索课程
     */
    @ApiOperation("搜索课程")
    @GetMapping("/search")
    public Result<List<Course>> searchCourses(@RequestParam String keyword) {
        try {
            List<Course> courses = courseService.searchCourses(keyword);
            return Result.success(courses);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有课程列表
     */
    @ApiOperation("获取所有课程列表")
    @GetMapping("/list")
    public Result<List<Course>> getAllCourses() {
        try {
            List<Course> courses = courseService.getAllCourses();
            return Result.success(courses);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询课程列表（管理员）
     */
    @ApiOperation("分页查询课程列表")
    @GetMapping("/page")
    public Result<IPage<Course>> pageCourses(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String college) {
        try {
            IPage<Course> result = courseService.pageCourses(page, pageSize, keyword, college);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新课程（管理员）
     */
    @ApiOperation("更新课程")
    @PutMapping("/update")
    public Result<Course> updateCourse(@RequestBody Course course) {
        try {
            Course updated = courseService.updateCourse(course);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除课程（管理员）
     */
    @ApiOperation("删除课程")
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        try {
            boolean success = courseService.deleteCourse(id);
            if (success) {
                return Result.success();
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ISBN获取关联的课程列表
     */
    @ApiOperation("根据ISBN获取关联的课程列表")
    @GetMapping("/getByIsbn")
    public Result<List<Course>> getCoursesByIsbn(@RequestParam String isbn) {
        try {
            List<Course> courses = courseService.getCoursesByIsbn(isbn);
            return Result.success(courses);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据课程ID获取书籍ID列表
     */
    @ApiOperation("根据课程ID获取书籍ID列表")
    @GetMapping("/getBooks/{courseId}")
    public Result<List<Long>> getBookIdsByCourseId(@PathVariable Long courseId) {
        try {
            List<Long> bookIds = courseService.getBookIdsByCourseId(courseId);
            return Result.success(bookIds);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 添加书籍-课程关联
     */
    @ApiOperation("添加书籍-课程关联")
    @PostMapping("/addBookRelation")
    public Result<Void> addBookRelation(
            @RequestParam Long bookId,
            @RequestParam Long courseId) {
        try {
            bookCourseRelationService.addRelation(bookId, courseId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量添加书籍-课程关联（发布书籍时使用）
     */
    @ApiOperation("批量添加书籍-课程关联")
    @PostMapping("/batchAddBookRelations")
    public Result<Void> batchAddBookRelations(
            @RequestBody Map<String, Object> params) {
        try {
            System.out.println("=== 收到批量关联请求 ===");
            System.out.println("params: " + params);
            
            if (params == null || params.isEmpty()) {
                System.err.println("params 为空！");
                return Result.error("参数为空");
            }
            
            Object bookIdObj = params.get("bookId");
            if (bookIdObj == null) {
                System.err.println("bookId 为空！");
                return Result.error("bookId 不能为空");
            }
            
            Long bookId = Long.valueOf(bookIdObj.toString());
            List<Long> courseIds = new ArrayList<>();
            Object courseIdsObj = params.get("courseIds");
            
            System.out.println("bookId: " + bookId);
            System.out.println("courseIdsObj: " + courseIdsObj);
            System.out.println("courseIdsObj type: " + (courseIdsObj != null ? courseIdsObj.getClass().getName() : "null"));
            
            if (courseIdsObj == null) {
                System.err.println("courseIds 为空！");
                return Result.error("courseIds 不能为空");
            }
            
            if (courseIdsObj instanceof List) {
                for (Object id : (List<?>) courseIdsObj) {
                    if (id != null) {
                        courseIds.add(Long.valueOf(id.toString()));
                    }
                }
            }
            
            System.out.println("解析后的 courseIds: " + courseIds);
            
            boolean result = bookCourseRelationService.batchAddRelations(bookId, courseIds);
            System.out.println("批量关联结果: " + result);
            
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("批量关联失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
