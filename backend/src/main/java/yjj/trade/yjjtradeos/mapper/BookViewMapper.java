package yjj.trade.yjjtradeos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import yjj.trade.yjjtradeos.entity.BookView;

import java.util.List;
import java.util.Map;

/**
 * 书籍浏览记录Mapper接口
 */
@Mapper
public interface BookViewMapper extends BaseMapper<BookView> {

    /**
     * 获取用户浏览的所有书籍及其浏览次数
     * @param userId 用户ID
     * @return 书籍ID和浏览次数的映射列表
     */
    @Select("SELECT book_id, view_count FROM book_view WHERE user_id = #{userId} ORDER BY view_count DESC")
    List<Map<String, Object>> getUserViewBooks(@Param("userId") Long userId);

    /**
     * 获取用户购买的所有书籍
     * @param userId 用户ID
     * @return 书籍ID列表
     */
    @Select("SELECT DISTINCT book_id FROM `order` WHERE user_id = #{userId} AND status IN ('PAID', 'SHIPPED', 'COMPLETED')")
    List<Long> getUserPurchasedBooks(@Param("userId") Long userId);

    /**
     * 批量插入或更新浏览记录
     * 注意：这个SQL需要在XML中实现
     */
    int incrementViewCount(@Param("userId") Long userId, @Param("bookId") Long bookId);
}
