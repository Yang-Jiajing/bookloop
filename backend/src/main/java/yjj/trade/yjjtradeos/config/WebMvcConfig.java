package yjj.trade.yjjtradeos.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import yjj.trade.yjjtradeos.interceptor.AuthInterceptor;
import yjj.trade.yjjtradeos.interceptor.RoleInterceptor;

/**
 * Web MVC配置类
 */
@Slf4j
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Autowired
    private RoleInterceptor roleInterceptor;

    /**
     * 跨域配置
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 拦截器配置
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("========== 开始配置拦截器 ==========");
        log.info("AuthInterceptor: {}", authInterceptor);
        log.info("RoleInterceptor: {}", roleInterceptor);

        // 注意：由于 Context Path 是 /api，实际的 requestURI 不包含 /api 前缀
        // 例如：浏览器请求 /api/user/login，Spring 内部实际请求 URI 是 /user/login

        // 认证拦截器 - 拦截所有需要认证的路径
        InterceptorRegistration authRegistration = registry.addInterceptor(authInterceptor);
        authRegistration.addPathPatterns(
                "/**"                // 拦截所有路径（context-path 已经是 /api）
        );
        authRegistration.excludePathPatterns(
                "/user/login",          // 登录接口
                "/user/register",       // 注册接口
                "/user/email-register", // 邮箱验证码注册
                "/user/email-login",    // 邮箱验证码登录
                "/user/reset-password-email",  // 邮箱重置密码（忘记密码）
                "/email/send-code",     // 发送验证码接口
                "/email/verify-code",   // 验证验证码接口
                "/swagger-ui/**",       // Swagger UI
                "/webjars/**",          // Swagger资源
                "/v3/api-docs/**",      // Swagger API文档
                "/upload/**",           // 上传文件（静态资源，无需认证）
                "/error"                // 错误页面
        );
        authRegistration.order(1);
        log.info("✓ AuthInterceptor 配置完成 (order=1) - 拦截路径: /**");

        // 角色权限拦截器 - 拦截所有需要权限控制的路径
        InterceptorRegistration roleRegistration = registry.addInterceptor(roleInterceptor);
        roleRegistration.addPathPatterns(
                "/**"                // 拦截所有路径（context-path 已经是 /api）
        );
        roleRegistration.excludePathPatterns(
                "/user/login",          // 登录接口
                "/user/register",       // 注册接口
                "/user/email-register", // 邮箱验证码注册
                "/user/email-login",    // 邮箱验证码登录
                "/user/reset-password-email",  // 邮箱重置密码（忘记密码）
                "/email/send-code",     // 发送验证码接口
                "/email/verify-code",   // 验证验证码接口
                "/swagger-ui/**",       // Swagger UI
                "/webjars/**",          // Swagger资源
                "/v3/api-docs/**",      // Swagger API文档
                "/upload/**",           // 上传文件（静态资源，无需认证）
                "/book/list",           // 书籍列表（公开）
                "/book/detail/**"       // 书籍详情（公开）
        );
        roleRegistration.order(2);
        log.info("✓ RoleInterceptor 配置完成 (order=2) - 拦截路径: /**");

        log.info("========== 拦截器配置完成 ==========");
    }

    /**
     * Swagger 资源映射配置
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Swagger UI 3.0 资源映射
        registry.addResourceHandler("/swagger-ui/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/springfox-swagger-ui/")
                .resourceChain(false);
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/")
                .resourceChain(false);
    }
}
