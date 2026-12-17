package yjj.trade.yjjtradeos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import yjj.trade.yjjtradeos.entity.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    // 使用 MyBatis Plus 提供的通用 CRUD 方法即可
    // 不需要额外的自定义方法
}
