package com.example.studentmanager.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.studentmanager.common.JwtUtils;
import com.example.studentmanager.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行 OPTIONS 请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token)) {
            // 如果 token 带有 Bearer 前缀，去掉它
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String username = jwtUtils.getUsernameFromToken(token);
            if (username != null) {
                return true;
            }
        }

        returnError(response, "未登录或登录已过期");
        return false;
    }

    private void returnError(HttpServletResponse response, String msg) throws IOException {
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(401, msg)));
    }
}
