package yjj.trade.yjjtradeos.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;
import yjj.trade.yjjtradeos.common.Result;
import yjj.trade.yjjtradeos.entity.User;
import yjj.trade.yjjtradeos.service.UserService;
import yjj.trade.yjjtradeos.util.JwtUtil;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 管理员权限过滤器
 * 作为拦截器的备用方案，确保管理员接口的安全性
 */
@Slf4j
@WebFilter(urlPatterns = {"/admin/*", "/admin/**"}, filterName = "adminFilter")
@Order(1)
public class AdminFilter implements Filter {

    private UserService userService;
    private ObjectMapper objectMapper;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("AdminFilter 初始化成功");

        // 从 Spring 容器中获取 Bean
        WebApplicationContext context = WebApplicationContextUtils
                .getWebApplicationContext(filterConfig.getServletContext());
        if (context != null) {
            this.userService = context.getBean(UserService.class);
            this.objectMapper = context.getBean(ObjectMapper.class);
            log.info("AdminFilter - 成功从 Spring 容器获取依赖");
        } else {
            log.error("AdminFilter - 无法获取 Spring 上下文");
            throw new ServletException("无法获取 Spring 上下文");
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestURI = httpRequest.getRequestURI();
        log.info("AdminFilter - 请求URI: {}", requestURI);

        // 获取 Token
        String token = httpRequest.getHeader("Authorization");
        if (token == null) {
            log.warn("AdminFilter - 未提供Token: {}", requestURI);
            writeResponse(httpResponse, 401, "未登录或登录已过期");
            return;
        }

        log.info("AdminFilter - 原始Token: {}", token);

        // 标准格式：Bearer {token}（必须有空格）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);  // 去掉 "Bearer " 前缀（包括空格）
            log.info("AdminFilter - 去除Bearer前缀后Token长度: {}", token.length());
        }

        // 解析 Token
        Long userId;
        try {
            userId = JwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            log.error("AdminFilter - Token无效: {}", e.getMessage());
            writeResponse(httpResponse, 401, "未登录或登录已过期");
            return;
        }

        // 查询用户
        User user = userService.getById(userId);
        if (user == null) {
            log.warn("AdminFilter - 用户不存在: userId={}", userId);
            writeResponse(httpResponse, 401, "用户不存在");
            return;
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            log.warn("AdminFilter - 用户已被禁用: userId={}", userId);
            writeResponse(httpResponse, 401, "用户已被禁用");
            return;
        }

        // 检查角色
        if (!"ADMIN".equals(user.getRole())) {
            log.warn("AdminFilter - 用户[{}]无权限访问: role={}", user.getUsername(), user.getRole());
            writeResponse(httpResponse, 403, "无权限访问");
            return;
        }

        log.info("AdminFilter - 权限验证通过: userId={}, username={}, role={}", userId, user.getUsername(), user.getRole());
        
        // 将 userId 设置到 request attribute 中，供后续的 Interceptor 使用
        httpRequest.setAttribute("userId", userId);
        httpRequest.setAttribute("user", user);
        
        chain.doFilter(request, response);
    }

    private void writeResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = Result.error(status == 401 ? "未登录或登录已过期" : "无权限访问");
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }

    @Override
    public void destroy() {
        log.info("AdminFilter 销毁");
    }
}
