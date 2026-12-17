package yjj.trade.yjjtradeos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import yjj.trade.yjjtradeos.entity.EmailCode;
import org.apache.ibatis.annotations.Mapper;

/**
 * 邮箱验证码 Mapper
 */
@Mapper
public interface EmailCodeMapper extends BaseMapper<EmailCode> {
}
