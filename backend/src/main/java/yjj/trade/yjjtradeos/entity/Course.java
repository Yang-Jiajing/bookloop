package yjj.trade.yjjtradeos.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 课程实体类
 */
@Data
@TableName("course")
public class Course implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 课程ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 课程名称
     */
    @TableField("course_name")
    private String courseName;

    /**
     * 课程代码
     */
    @TableField("course_code")
    private String courseCode;

    /**
     * 学院
     */
    private String college;

    /**
     * 关联的ISBN列表（数据库字段，多个ISBN用逗号分隔）
     */
    @TableField("isbn_list")
    private String isbnList;

    /**
     * 关联的ISBN列表（用于前端交互，数组形式）
     */
    @TableField(exist = false)
    private List<String> isbnArray;

    /**
     * 课程描述
     */
    private String description;

    /**
     * 关联的书籍数量（非数据库字段）
     */
    @TableField(exist = false)
    private Integer bookCount;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 将isbnList字符串转换为isbnArray列表
     */
    public void convertIsbnListToArray() {
        if (this.isbnList != null && !this.isbnList.trim().isEmpty()) {
            this.isbnArray = new ArrayList<>();
            String[] isbns = this.isbnList.split(",");
            for (String isbn : isbns) {
                String trimmedIsbn = isbn.trim();
                if (!trimmedIsbn.isEmpty()) {
                    this.isbnArray.add(trimmedIsbn);
                }
            }
        }
    }

    /**
     * 将isbnArray列表转换为isbnList字符串
     */
    public void convertIsbnArrayToList() {
        if (this.isbnArray != null && !this.isbnArray.isEmpty()) {
            this.isbnList = String.join(",", this.isbnArray);
        } else {
            this.isbnList = null;
        }
    }
}
