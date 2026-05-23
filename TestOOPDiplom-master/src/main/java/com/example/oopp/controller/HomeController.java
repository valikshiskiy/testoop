package com.example.oopp.controller;

import com.example.oopp.model.User;
import com.example.oopp.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final AuthService authService;
    public HomeController(AuthService authService) {
        this.authService = authService;
    }
    @GetMapping("/")
    public String home(HttpServletRequest request, HttpSession session) {
        if (session.getAttribute("username") != null) {
            return getRedirectByRole(session);
        }
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("remember_user".equals(c.getName())) {
                    String username = c.getValue();
                    User user = authService.findAll().stream()
                            .filter(u -> u.getUsername().equals(username))
                            .findFirst().orElse(null);
                    if (user != null) {
                        session.setAttribute("username", user.getUsername());
                        if ("TEACHER".equals(user.getRole())) session.setAttribute("teacher", true);
                        else session.setAttribute("student", true);
                        return getRedirectByRole(session);
                    }
                }
            }
        }
        return "index";
    }
    private String getRedirectByRole(HttpSession session) {
        if (session.getAttribute("admin") != null) return "redirect:/admin/users";
        if (session.getAttribute("teacher") != null) return "redirect:/teacher";
        return "redirect:/student";
    }
}