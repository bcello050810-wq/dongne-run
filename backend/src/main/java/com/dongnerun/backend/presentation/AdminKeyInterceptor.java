package com.dongnerun.backend.presentation;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * /api/admin/** 요청이 컨트롤러에 닿기 전에 X-Admin-Key 헤더를 검사한다.
 */
@Component
public class AdminKeyInterceptor implements HandlerInterceptor {

    public static final String HEADER = "X-Admin-Key";

    private final String adminKey;

    public AdminKeyInterceptor(@Value("${dongnerun.admin-key}") String adminKey) {
        this.adminKey = adminKey;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!adminKey.equals(request.getHeader(HEADER))) {
            throw new AdminAuthException();
        }
        return true;
    }
}