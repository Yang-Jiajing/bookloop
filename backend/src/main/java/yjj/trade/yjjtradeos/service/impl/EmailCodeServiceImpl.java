package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import yjj.trade.yjjtradeos.entity.EmailCode;
import yjj.trade.yjjtradeos.mapper.EmailCodeMapper;
import yjj.trade.yjjtradeos.service.EmailCodeService;

import java.time.LocalDateTime;

/**
 * 邮箱验证码服务实现类
 */
@Slf4j
@Service
public class EmailCodeServiceImpl implements EmailCodeService {

    @Autowired
    private EmailCodeMapper emailCodeMapper;

    /**
     * 保存验证码
     */
    @Override
    public void saveCode(String email, String code, String type) {
        // 先删除该邮箱同一类型的旧验证码（防止重复验证）
        LambdaUpdateWrapper<EmailCode> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(EmailCode::getEmail, email)
                .eq(EmailCode::getType, type);
        emailCodeMapper.delete(updateWrapper);

        // 保存新验证码
        EmailCode emailCode = new EmailCode();
        emailCode.setEmail(email);
        emailCode.setCode(code);
        emailCode.setType(type);
        emailCode.setExpireTime(LocalDateTime.now().plusMinutes(5)); // 5分钟后过期
        emailCode.setUsed(false);
        emailCode.setCreatedAt(LocalDateTime.now());
        emailCode.setUpdatedAt(LocalDateTime.now());

        emailCodeMapper.insert(emailCode);

        log.info("保存验证码成功，邮箱：{}，类型：{}，过期时间：{}", email, type, emailCode.getExpireTime());
    }

    /**
     * 验证验证码
     */
    @Override
    public boolean verifyCode(String email, String code, String type) {
        // 查询未使用的、未过期的验证码
        LambdaQueryWrapper<EmailCode> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EmailCode::getEmail, email)
                .eq(EmailCode::getCode, code)
                .eq(EmailCode::getType, type)
                .eq(EmailCode::getUsed, false)
                .gt(EmailCode::getExpireTime, LocalDateTime.now())
                .orderByDesc(EmailCode::getCreatedAt)
                .last("LIMIT 1");

        EmailCode emailCode = emailCodeMapper.selectOne(queryWrapper);

        if (emailCode != null) {
            log.info("验证码验证成功，邮箱：{}，类型：{}", email, type);
            return true;
        } else {
            log.warn("验证码验证失败，邮箱：{}，类型：{}", email, type);
            return false;
        }
    }

    /**
     * 标记验证码为已使用
     */
    @Override
    public void markAsUsed(String email, String code, String type) {
        LambdaUpdateWrapper<EmailCode> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(EmailCode::getEmail, email)
                .eq(EmailCode::getCode, code)
                .eq(EmailCode::getType, type)
                .eq(EmailCode::getUsed, false);

        EmailCode updateEntity = new EmailCode();
        updateEntity.setUsed(true);
        updateEntity.setUpdatedAt(LocalDateTime.now());

        emailCodeMapper.update(updateEntity, updateWrapper);

        log.info("验证码标记为已使用，邮箱：{}，类型：{}", email, type);
    }

    /**
     * 清理过期验证码
     */
    @Override
    public void cleanExpiredCodes() {
        LambdaQueryWrapper<EmailCode> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.lt(EmailCode::getExpireTime, LocalDateTime.now())
                .or()
                .eq(EmailCode::getUsed, true);

        int count = emailCodeMapper.delete(queryWrapper);

        if (count > 0) {
            log.info("清理过期验证码成功，共清理：{} 条", count);
        }
    }
}
