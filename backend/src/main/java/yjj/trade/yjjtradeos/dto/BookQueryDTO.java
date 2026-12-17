package yjj.trade.yjjtradeos.dto;

import lombok.Data;

import java.util.List;

/**
 * 书籍查询DTO
 */
@Data
public class BookQueryDTO {

    /**
     * 当前页
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;

    /**
     * 关键词
     */
    private String keyword;

    /**
     * 分类
     */
    private String category;

    /**
     * 书籍ID列表（用于按课程搜索）
     */
    private List<Long> bookIds;
}
