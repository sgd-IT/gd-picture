package com.company.gdpicturebackend.annotation;

import com.company.gdpicturebackend.exception.BusinessException;
import com.company.gdpicturebackend.exception.ErrorCode;
import com.company.gdpicturebackend.model.entity.User;
import com.company.gdpicturebackend.model.enums.UserRoleEnum;
import com.company.gdpicturebackend.service.UserService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Set;

@Aspect
@Component
public class AuthInterceptor {

    /**
     * 免登录白名单，命中就直接放行。
     */
    private static final Set<String> WHITE_LIST = Set.of(
            "/file/test/download",
            "/file/upload",
            "/picture/upload"
    );

    @Resource
    private UserService userService;

    /**
     * 执行拦截
     *
     * @param joinPoint 切入点
     * @param authCheck 权限校验注解
     */
    @Around("@annotation(authCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        String mustRole = authCheck.mustRole();
        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        // 白名单必须在取登录用户之前判断，否则未登录时 getLoginUser 已经把请求打回去了
        if (isWhiteListed(request)) {
            return joinPoint.proceed();
        }
        // 当前登录用户
        User loginUser = userService.getLoginUser(request);
        UserRoleEnum mustRoleEnum = UserRoleEnum.getEnumByValue(mustRole);
        // 不需要权限，放行
        if (mustRoleEnum == null) {
            return joinPoint.proceed();
        }
        // 以下为：必须有该权限才通过
        // 获取当前用户具有的权限
        UserRoleEnum userRoleEnum = UserRoleEnum.getEnumByValue(loginUser.getUserRole());
        // 没有权限，拒绝
        if (userRoleEnum == null) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 要求必须有管理员权限，但用户没有管理员权限，拒绝
        if (UserRoleEnum.ADMIN.equals(mustRoleEnum) && !UserRoleEnum.ADMIN.equals(userRoleEnum)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 通过权限校验，放行
        return joinPoint.proceed();
    }

    /**
     * 判断当前请求是否命中免登录白名单
     *
     * @param request 当前请求
     * @return true 表示命中白名单，可以直接放行
     */
    private boolean isWhiteListed(HttpServletRequest request) {
        // 用 servletPath 而不是 requestURI：以后要是配了 context-path，requestURI 会带上前缀导致白名单失效
        return WHITE_LIST.contains(request.getServletPath());
    }
}
