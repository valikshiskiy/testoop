package com.example.oopp.service;

import com.example.oopp.model.SystemSettings;
import com.example.oopp.model.User;
import com.example.oopp.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class UserStatusInterceptor implements HandlerInterceptor {
    @Autowired
    private UserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        if (SystemSettings.maintenanceMode && session.getAttribute("admin") == null) {
            String uri = request.getRequestURI();
            if (!uri.equals("/login") && !uri.startsWith("/css") && !uri.startsWith("/js")) {
                response.sendRedirect("/login?error=maintenance");
                return false;
            }
        }
        String username = (String) session.getAttribute("username");
        Integer sessionVersion = (Integer) session.getAttribute("sessionVersion");
        if (username != null) {
            User user = userRepository.findByUsername(username).orElse(null);
            if (user == null || user.isBlocked()) {
                session.invalidate();
                response.sendRedirect("/login?error=blocked");
                return false;
            }
            if (sessionVersion != null && sessionVersion < user.getSessionVersion()) {
                session.invalidate();
                response.sendRedirect("/login?error=session_expired");
                return false;
            }
        }
        return true;
    }
}