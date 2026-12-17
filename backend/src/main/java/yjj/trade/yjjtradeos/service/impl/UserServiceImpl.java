package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import yjj.trade.yjjtradeos.common.BusinessException;
import yjj.trade.yjjtradeos.common.ResultCode;
import yjj.trade.yjjtradeos.entity.User;
import yjj.trade.yjjtradeos.mapper.UserMapper;
import yjj.trade.yjjtradeos.service.UserService;
import yjj.trade.yjjtradeos.util.JwtUtil;

/**
 * 用户Service实现类
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    /**
     * Token 过期时间：7 天
     */
    private static final long TOKEN_EXPIRE_TIME = 7 * 24 * 60 * 60 * 1000;

    @Override
    public String login(String username, String password) {
        // 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = getOne(wrapper);

        // 用户不存在
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 密码错误
        if (!user.getPassword().equals(password)) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        // 账号禁用
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_ACCOUNT_DISABLED);
        }

        // 生成 token
        String newToken = JwtUtil.generateToken(user.getId(), user.getUsername());
        
        // 保存 login_token 到数据库（单点登录：覆盖旧 token）
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, user.getId())
                     .set(User::getLoginToken, newToken);
        update(updateWrapper);
        
        return newToken;
    }

    @Override
    public Long register(User user) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (count(wrapper) > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
        }

        // 设置默认值
        user.setCreditScore(100);
        user.setStatus(1);
        user.setRole("USER");  // 统一角色为普通用户

        // 保存用户
        save(user);
        return user.getId();
    }

    @Override
    public User getUserByToken(String token) {
        // 从 JWT 中解析用户 ID
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            throw new BusinessException(ResultCode.USER_TOKEN_INVALID);
        }

        // 从数据库验证 token 是否有效（单点登录：其他设备登录后此 token 失效）
        User checkUser = getById(userId);
        if (checkUser == null || !token.equals(checkUser.getLoginToken())) {
            throw new BusinessException(401, "账号已在其他设备登录，请重新登录");
        }

        // 查询用户信息
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 隐藏密码
        user.setPassword(null);

        // 设置默认头像（如果用户没有设置头像）
        if (!org.springframework.util.StringUtils.hasText(user.getAvatar())) {
            user.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + user.getUsername());
        }

        return user;
    }

    @Override
    public boolean updateUserInfo(User user) {
        User existUser = getById(user.getId());
        if (existUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 只更新允许修改的字段
        if (StringUtils.hasText(user.getNickname())) {
            existUser.setNickname(user.getNickname());
        }
        if (StringUtils.hasText(user.getAvatar())) {
            existUser.setAvatar(user.getAvatar());
        }
        if (StringUtils.hasText(user.getPhone())) {
            existUser.setPhone(user.getPhone());
        }
        if (StringUtils.hasText(user.getEmail())) {
            existUser.setEmail(user.getEmail());
        }

        return updateById(existUser);
    }

    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 旧密码验证
        if (!user.getPassword().equals(oldPassword)) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        user.setPassword(newPassword);
        return updateById(user);
    }

    @Override
    public User getUserByEmail(String email) {
        if (!org.springframework.util.StringUtils.hasText(email)) {
            return null;
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        return getOne(wrapper);
    }

    @Override
    public String emailLogin(String email) {
        // 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        User user = getOne(wrapper);

        // 用户不存在
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 账号禁用
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_ACCOUNT_DISABLED);
        }

        // 生成token并保存到数据库（单点登录：覆盖旧token）
        String newToken = JwtUtil.generateToken(user.getId(), user.getUsername());
        user.setLoginToken(newToken);
        updateById(user);
        
        return newToken;
    }

    @Override
    public boolean resetPasswordByEmail(String email, String code, String newPassword) {
        // 根据邮箱查找用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        User user = getOne(wrapper);

        // 用户不存在
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 更新密码
        user.setPassword(newPassword);
        return updateById(user);
    }

    @Override
    public boolean changeEmail(Long userId, String newEmail, String verificationCode) {
        // 查找用户
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 检查新邮箱是否已被其他用户使用
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, newEmail);
        wrapper.ne(User::getId, userId); // 排除自己
        if (count(wrapper) > 0) {
            throw new BusinessException(ResultCode.USER_EMAIL_ALREADY_EXIST);
        }

        // 更新邮箱
        user.setEmail(newEmail);
        return updateById(user);
    }

    @Override
    public User getUserByStudentId(String studentId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStudentId, studentId);
        return getOne(wrapper);
    }

    @Override
    public boolean updateCreditScore(Long userId, Integer delta) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 计算新信誉分
        Integer newScore = user.getCreditScore() + delta;

        // 限制信誉分范围：0-100
        newScore = Math.max(0, Math.min(100, newScore));

        // 更新信誉分
        user.setCreditScore(newScore);
        return updateById(user);
    }

    @Override
    public boolean setUserLocation(Long userId, Double latitude, Double longitude, String locationAddress, String locationName) {
        log.info("开始设置用户位置 - userId: {}, latitude: {}, longitude: {}, address: {}, name: {}",
                userId, latitude, longitude, locationAddress, locationName);

        // 使用 UpdateWrapper 显式更新字段
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId)
                    .set(User::getLatitude, latitude)
                    .set(User::getLongitude, longitude)
                    .set(User::getLocationAddress, locationAddress)
                    .set(User::getLocationName, locationName);

        boolean result = update(updateWrapper);
        log.info("位置更新结果 - userId: {}, success: {}", userId, result);

        // 验证更新是否成功
        if (result) {
            User updatedUser = getById(userId);
            log.info("验证更新后的用户信息 - userId: {}, latitude: {}, longitude: {}, locationAddress: {}, locationName: {}",
                    updatedUser.getId(),
                    updatedUser.getLatitude(),
                    updatedUser.getLongitude(),
                    updatedUser.getLocationAddress(),
                    updatedUser.getLocationName());
        }

        return result;
    }
}
