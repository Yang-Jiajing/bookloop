package yjj.trade.yjjtradeos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import yjj.trade.yjjtradeos.entity.Cart;
import org.apache.ibatis.annotations.Mapper;

/**
 * 购物车Mapper接口
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {
    // 使用 MyBatis Plus 提供的通用 CRUD 方法即可
    // 不需要额外的自定义方法
}
