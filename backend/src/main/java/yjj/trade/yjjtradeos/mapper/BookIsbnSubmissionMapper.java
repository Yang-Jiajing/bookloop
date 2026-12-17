package yjj.trade.yjjtradeos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import yjj.trade.yjjtradeos.entity.BookIsbnSubmission;
import org.apache.ibatis.annotations.Mapper;

/**
 * ISBN 书籍信息提交记录 Mapper
 */
@Mapper
public interface BookIsbnSubmissionMapper extends BaseMapper<BookIsbnSubmission> {
}
