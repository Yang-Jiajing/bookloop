package yjj.trade.yjjtradeos.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import yjj.trade.yjjtradeos.common.BusinessException;
import yjj.trade.yjjtradeos.common.ResultCode;
import yjj.trade.yjjtradeos.entity.User;
import yjj.trade.yjjtradeos.service.UserService;
import yjj.trade.yjjtradeos.util.JwtUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 认证拦截器
 * 解析Token并将用户信息设置到request中
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();
        log.info("AuthInterceptor - 请求URI: {}", requestURI);

        // 获取不包含context-path的路径
        String servletPath = request.getServletPath();
        log.info("AuthInterceptor - ServletPath: {}", servletPath);

        // 定义不需要认证的路径集合
        String[] excludePaths = {
            "/user/login",
            "/user/register",
            "/user/email-register",
            "/user/email-login",
            "/user/reset-password-email",  // 邮箱重置密码（忘记密码）
            "/email/send-code",
            "/email/verify-code"
        };

        // 检查是否在排除路径中
        for (String excludePath : excludePaths) {
            if (excludePath.equals(servletPath)) {
                log.info("AuthInterceptor - 跳过认证: {}", servletPath);
                return true;
            }
        }

        log.warn("AuthInterceptor - 路径不在排除列表中: {}", servletPath);

        // 获取Token
        String token = request.getHeader("Authorization");
        if (token == null) {
            log.warn("AuthInterceptor - 未提供Token: {}", requestURI);
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        log.info("AuthInterceptor - 原始Token: {}", token);

        // 标准格式：Bearer {token}（必须有空格）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);  // 去掉 "Bearer " 前缀（包括空格）
            log.info("AuthInterceptor - 去除Bearer前缀后Token长度: {}", token.length());
        }

        // 解析Token获取用户ID
        Long userId;
        try {
            userId = JwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            log.error("AuthInterceptor - 解析Token失败: {}", e.getMessage());
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 查询用户信息（单点登录：验证token一致性）
        User user = userService.getUserByToken(token);
        if (user == null) {
            log.warn("AuthInterceptor - 用户不存在: userId={}", userId);
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            log.warn("AuthInterceptor - 用户已被禁用: userId={}", userId);
            throw new BusinessException(ResultCode.USER_ACCOUNT_DISABLED);
        }

        // 将用户信息设置到request attribute中
        request.setAttribute("currentUser", user);
        request.setAttribute("userId", userId);

        log.info("AuthInterceptor - 认证成功: userId={}, username={}, role={}", userId, user.getUsername(), user.getRole());
        return true;
    }
}
