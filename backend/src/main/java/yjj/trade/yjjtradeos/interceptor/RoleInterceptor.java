package yjj.trade.yjjtradeos.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import yjj.trade.yjjtradeos.annotation.RequireRole;
import yjj.trade.yjjtradeos.common.BusinessException;
import yjj.trade.yjjtradeos.common.ResultCode;
import yjj.trade.yjjtradeos.entity.User;
import yjj.trade.yjjtradeos.enums.RoleEnum;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 角色权限拦截器
 * 检查用户是否具有访问特定接口所需的角色
 */
@Slf4j
@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();
        log.info("RoleInterceptor - 开始处理请求: {}", requestURI);

        // 如果不是方法处理器，直接放行
        if (!(handler instanceof HandlerMethod)) {
            log.info("RoleInterceptor - 不是方法处理器，放行: {}", requestURI);
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequireRole classAnnotation = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        RequireRole methodAnnotation = handlerMethod.getMethodAnnotation(RequireRole.class);

        log.info("RoleInterceptor - 类注解: {}, 方法注解: {}",
                classAnnotation != null, methodAnnotation != null);

        // 如果类和方法都没有 @RequireRole 注解，直接放行
        if (classAnnotation == null && methodAnnotation == null) {
            log.info("RoleInterceptor - 无权限注解，放行: {}", requestURI);
            return true;
        }

        // 从request中获取用户信息（由AuthInterceptor设置）
        User user = (User) request.getAttribute("currentUser");
        if (user == null) {
            log.error("RoleInterceptor - 用户信息为空: {}", requestURI);
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        log.info("RoleInterceptor - 当前用户: {}, 角色: {}", user.getUsername(), user.getRole());

        // 确定需要的角色
        RoleEnum[] requiredRoles;
        if (methodAnnotation != null) {
            requiredRoles = methodAnnotation.value();
        } else {
            requiredRoles = classAnnotation.value();
        }

        log.info("RoleInterceptor - 需要的角色: {}", (Object[]) requiredRoles);

        // 获取用户的角色枚举
        RoleEnum userRole = RoleEnum.getByCode(user.getRole());

        // 检查用户角色
        boolean hasPermission = false;
        for (RoleEnum role : requiredRoles) {
            if (role == userRole) {
                hasPermission = true;
                break;
            }
        }

        if (!hasPermission) {
            log.warn("RoleInterceptor - 用户[{}]无权限访问接口[{}], 角色: {}, 需要角色: {}",
                    user.getUsername(), requestURI, user.getRole(), requiredRoles);
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        log.info("RoleInterceptor - 权限验证通过: {}", requestURI);
        return true;
    }
}
