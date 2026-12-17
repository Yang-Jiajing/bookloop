package yjj.trade.yjjtradeos.service;
import com.baomidou.mybatisplus.extension.service.IService;
import yjj.trade.yjjtradeos.entity.User;

/**
 * 用户Service接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return token
     */
    String login(String username, String password);

    /**
     * 用户注册
     *
     * @param user 用户信息
     * @return 用户ID
     */
    Long register(User user);

    /**
     * 根据Token获取用户信息
     *
     * @param token token
     * @return 用户信息
     */
    User getUserByToken(String token);

    /**
     * 更新用户信息
     *
     * @param user 用户信息
     * @return 是否成功
     */
    boolean updateUserInfo(User user);

    /**
     * 修改密码
     *
     * @param userId      用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否成功
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 根据邮箱获取用户信息
     *
     * @param email 邮箱
     * @return 用户信息
     */
    User getUserByEmail(String email);

    /**
     * 邮箱验证码登录
     *
     * @param email 邮箱
     * @return token
     */
    String emailLogin(String email);

    /**
     * 通过邮箱验证码重置密码
     *
     * @param email       邮箱
     * @param code        验证码
     * @param newPassword 新密码
     * @return 是否成功
     */
    boolean resetPasswordByEmail(String email, String code, String newPassword);

    /**
     * 修改邮箱
     *
     * @param userId          用户ID
     * @param newEmail        新邮箱
     * @param verificationCode 验证码
     * @return 是否成功
     */
    boolean changeEmail(Long userId, String newEmail, String verificationCode);

    /**
     * 根据学号获取用户信息
     *
     * @param studentId 学号
     * @return 用户信息
     */
    User getUserByStudentId(String studentId);

    /**
     * 更新用户信誉分
     *
     * @param userId  用户ID
     * @param delta   变化值（正数为加分，负数为扣分）
     * @return 是否成功
     */
    boolean updateCreditScore(Long userId, Integer delta);

    /**
     * 设置用户位置（自提点）
     *
     * @param userId 用户ID
     * @param latitude 纬度
     * @param longitude 经度
     * @param locationAddress 地址
     * @param locationName 位置名称
     * @return 是否成功
     */
    boolean setUserLocation(Long userId, Double latitude, Double longitude, String locationAddress, String locationName);
}
