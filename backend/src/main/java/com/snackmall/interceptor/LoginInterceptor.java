package com.snackmall.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snackmall.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class LoginInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行OPTIONS预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return true;
        }
        
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/admin/auth")) {
            return true;
        }
        if (uri.startsWith("/api/auth") || uri.startsWith("/api/ping")) {
            return true;
        }

        HttpSession session = request.getSession(false);

        // 管理端权限校验
        if (uri.startsWith("/api/admin")) {
            if (session != null && Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
                return true;
            }
            writeUnauthorized(response);
            return false;
        }

        // 普通用户登录校验
        if (session != null && session.getAttribute("userId") != null) {
            return true;
        }

        writeUnauthorized(response);
        return false;
    }

    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = Result.error("未登录");
        String json = objectMapper.writeValueAsString(result);
        response.getOutputStream().write(json.getBytes(StandardCharsets.UTF_8));
    }
}
