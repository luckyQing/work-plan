package io.github.luckyqing.shiro;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.luckyqing.common.JwtUtil;
import io.github.luckyqing.common.R;
import io.github.luckyqing.common.UserContext;
import io.github.luckyqing.enums.ResultCodeEnum;
import org.apache.shiro.web.filter.authc.BasicHttpAuthenticationFilter;
import org.apache.shiro.web.util.WebUtils;
import org.springframework.http.HttpStatus;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Collections;
import java.util.Set;

/**
 * JWT 过滤器
 * 从请求头提取 token，交给 Shiro 认证；
 * 需要先修改密码的 token（首次登录或密码被重置）只能调用修改密码接口
 */
public class JwtFilter extends BasicHttpAuthenticationFilter {

    /** 需要先修改密码时仍然允许调用的接口（不含 context-path） */
    private static final Set<String> PASSWORD_CHANGE_ALLOWED_PATHS =
            Collections.singleton("/api/user/changePassword");

    /** request 属性：本次请求因为需要先修改密码而被拒绝 */
    private static final String ATTR_PASSWORD_CHANGE_REQUIRED = JwtFilter.class.getName() + ".passwordChangeRequired";

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected boolean isLoginAttempt(ServletRequest request, ServletResponse response) {
        String token = getToken((HttpServletRequest) request);
        return token != null;
    }

    @Override
    protected boolean executeLogin(ServletRequest request, ServletResponse response) throws Exception {
        String token = getToken((HttpServletRequest) request);
        JwtToken jwtToken = new JwtToken(token);
        getSubject(request, response).login(jwtToken);
        // 将 userId 存入 ThreadLocal
        Long userId = JwtUtil.getUserId(token);
        if (userId != null) {
            UserContext.setUserId(userId);
            ((HttpServletRequest) request).setAttribute("userId", userId);
        }
        return true;
    }

    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue) {
        if (!isLoginAttempt(request, response)) {
            return false;
        }
        try {
            executeLogin(request, response);
        } catch (Exception e) {
            return false;
        }
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        if (JwtUtil.isPasswordChangeRequired(getToken(httpRequest))
                && !PASSWORD_CHANGE_ALLOWED_PATHS.contains(WebUtils.getPathWithinApplication(httpRequest))) {
            request.setAttribute(ATTR_PASSWORD_CHANGE_REQUIRED, Boolean.TRUE);
            return false;
        }
        return true;
    }

    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
        HttpServletResponse res = (HttpServletResponse) response;
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(HttpStatus.OK.value());
        R<Void> body = Boolean.TRUE.equals(request.getAttribute(ATTR_PASSWORD_CHANGE_REQUIRED))
                ? R.fail(ResultCodeEnum.PASSWORD_CHANGE_REQUIRED, ResultCodeEnum.PASSWORD_CHANGE_REQUIRED.getMsg())
                : R.fail(ResultCodeEnum.UNAUTHORIZED, "未登录或登录已过期");
        res.getWriter().write(objectMapper.writeValueAsString(body));
        return false;
    }

    @Override
    public void afterCompletion(ServletRequest request, ServletResponse response, Exception exception) throws Exception {
        UserContext.clear();
    }

    private String getToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
