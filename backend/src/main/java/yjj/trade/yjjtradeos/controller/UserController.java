package yjj.trade.yjjtradeos.controller;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.dto.ChangePasswordDTO;
import yjj.trade.yjjtradeos.dto.ChangeEmailDTO;
import yjj.trade.yjjtradeos.dto.SetLocationDTO;
import yjj.trade.yjjtradeos.dto.EmailLoginDTO;
import yjj.trade.yjjtradeos.dto.EmailRegisterDTO;
import yjj.trade.yjjtradeos.dto.EmailResetPasswordDTO;
import yjj.trade.yjjtradeos.dto.LoginDTO;
import yjj.trade.yjjtradeos.dto.RegisterDTO;
import yjj.trade.yjjtradeos.entity.User;
import yjj.trade.yjjtradeos.service.EmailService;
import yjj.trade.yjjtradeos.service.UserService;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 */
@Slf4j
@Api(tags = "用户管理")
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    @Autowired
    private EmailService emailService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户登录
     */
    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody LoginDTO loginDTO) {
        String token = userService.login(loginDTO.getUsername(), loginDTO.getPassword());
        User user = userService.getUserByToken(token);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);

        return Result.success(data);
    }

    /**
     * 用户注册
     */
    @ApiOperation("用户注册")
    @PostMapping("/register")
    public Result<Long> register(@Validated @RequestBody RegisterDTO registerDTO) {
        User user = new User();
        BeanUtils.copyProperties(registerDTO, user);
        Long userId = userService.register(user);
        return Result.success(userId);
    }

    /**
     * 获取用户信息
     */
    @ApiOperation("获取用户信息")
    @GetMapping("/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        // 从拦截器设置的 request attribute 中获取用户信息
        User user = (User) request.getAttribute("currentUser");
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    @ApiOperation("更新用户信息")
    @PutMapping("/update")
    public Result<Void> updateUserInfo(HttpServletRequest request, @RequestBody User user) {
        // 从拦截器设置的 request attribute 中获取当前用户ID
        User currentUser = (User) request.getAttribute("currentUser");
        user.setId(currentUser.getId());  // 确保只能更新自己的信息
        userService.updateUserInfo(user);
        return Result.success();
    }

    /**
     * 修改密码
     */
    @ApiOperation("修改密码")
    @PostMapping("/changePassword")
    public Result<Void> changePassword(HttpServletRequest request, @RequestBody ChangePasswordDTO changePasswordDTO) {
        // 从拦截器设置的 request attribute 中获取当前用户ID
        User currentUser = (User) request.getAttribute("currentUser");
        userService.changePassword(currentUser.getId(), changePasswordDTO.getOldPassword(), changePasswordDTO.getNewPassword());
        return Result.success();
    }

    /**
     * 邮箱验证码注册
     */
    @ApiOperation("邮箱验证码注册")
    @PostMapping("/email-register")
    public Result<Long> emailRegister(@Validated @RequestBody EmailRegisterDTO emailRegisterDTO) {
        // 验证验证码
        if (!emailService.verifyCode(emailRegisterDTO.getEmail(), emailRegisterDTO.getCode(), "REGISTER")) {
            return Result.error("验证码错误或已过期");
        }

        // 检查邮箱是否已被注册
        User existingUser = userService.getUserByEmail(emailRegisterDTO.getEmail());
        if (existingUser != null) {
            return Result.error("该邮箱已被注册，请直接登录");
        }

        // 创建用户
        User user = new User();
        BeanUtils.copyProperties(emailRegisterDTO, user);
        Long userId = userService.register(user);
        return Result.success(userId);
    }

    /**
     * 邮箱验证码登录
     */
    @ApiOperation("邮箱验证码登录")
    @PostMapping("/email-login")
    public Result<Map<String, Object>> emailLogin(@Validated @RequestBody EmailLoginDTO emailLoginDTO) {
        // 验证验证码
        if (!emailService.verifyCode(emailLoginDTO.getEmail(), emailLoginDTO.getCode(), "LOGIN")) {
            return Result.error("验证码错误或已过期");
        }

        // 通过邮箱登录
        String token = userService.emailLogin(emailLoginDTO.getEmail());
        User user = userService.getUserByToken(token);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);

        return Result.success(data);
    }

    /**
     * 邮箱验证码重置密码
     */
    @ApiOperation("邮箱验证码重置密码")
    @PostMapping("/reset-password-email")
    public Result<Void> resetPasswordByEmail(@Validated @RequestBody EmailResetPasswordDTO dto) {
        // 验证验证码
        if (!emailService.verifyCode(dto.getEmail(), dto.getCode(), "REGISTER")) {
            return Result.error("验证码错误或已过期");
        }

        // 重置密码
        boolean success = userService.resetPasswordByEmail(dto.getEmail(), dto.getCode(), dto.getNewPassword());
        if (success) {
            return Result.success();
        } else {
            return Result.error("密码重置失败");
        }
    }

    /**
     * 修改邮箱
     */
    @ApiOperation("修改邮箱")
    @PostMapping("/change-email")
    public Result<Void> changeEmail(HttpServletRequest request, @Validated @RequestBody ChangeEmailDTO dto) {
        // 从拦截器设置的 request attribute 中获取当前用户ID
        User currentUser = (User) request.getAttribute("currentUser");
        Long userId = currentUser.getId();

        // 验证验证码
        if (!emailService.verifyCode(dto.getNewEmail(), dto.getVerificationCode(), "REGISTER")) {
            return Result.error("验证码错误或已过期");
        }

        // 修改邮箱
        boolean success = userService.changeEmail(userId, dto.getNewEmail(), dto.getVerificationCode());
        if (success) {
            return Result.success();
        } else {
            return Result.error("邮箱修改失败");
        }
    }

    /**
     * 根据学号搜索用户
     */
    @ApiOperation("根据学号搜索用户")
    @GetMapping("/search")
    public Result<User> searchByStudentId(@RequestParam String studentId) {
        User user = userService.getUserByStudentId(studentId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 隐藏密码
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 设置用户位置（自提点）
     */
    @ApiOperation("设置用户位置")
    @PostMapping("/set-location")
    public Result<Void> setUserLocation(HttpServletRequest request, @Validated @RequestBody SetLocationDTO dto) {
        log.info("收到设置位置请求 - latitude: {}, longitude: {}, locationAddress: {}, locationName: {}",
                dto.getLatitude(), dto.getLongitude(), dto.getLocationAddress(), dto.getLocationName());

        // 从拦截器设置的 request attribute 中获取当前用户ID
        User currentUser = (User) request.getAttribute("currentUser");
        Long userId = currentUser.getId();

        log.info("当前用户ID: {}", userId);

        boolean success = userService.setUserLocation(userId, dto.getLatitude(), dto.getLongitude(), dto.getLocationAddress(), dto.getLocationName());

        log.info("设置位置结果: {}", success);

        if (success) {
            return Result.success();
        } else {
            return Result.error("设置位置失败");
        }
    }
}
