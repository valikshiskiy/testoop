package com.example.oopp.controller;

import com.example.oopp.model.SystemSettings;
import com.example.oopp.model.User;
import com.example.oopp.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error, Model model) {
        model.addAttribute("isMaintenance", SystemSettings.maintenanceMode);
        if ("blocked".equals(error)) {
            model.addAttribute("errorText", "Ваш доступ було припинено або акаунт видалено.");
        } else if ("maintenance".equals(error)) {
            model.addAttribute("errorText", "На сайті проводяться технічні роботи.");
        }
        return "login";
    }
    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam(required = false) String remember,
                          HttpServletResponse response,
                          HttpSession session,
                          Model model) {
        session.removeAttribute("admin");
        session.removeAttribute("teacher");
        session.removeAttribute("student");
        session.removeAttribute("username");
        User user = authService.login(username, password);
        if (user != null) {
            if (SystemSettings.maintenanceMode && !"ADMIN".equals(user.getRole())) {
                return "redirect:/login?error=maintenance";
            }
            if (user.isBlocked()) {
                model.addAttribute("error", "Ваш акаунт заблоковано адміністратором.");
                return "login";
            }
            session.setAttribute("username", username);
            session.setAttribute("sessionVersion", user.getSessionVersion());
            if ("on".equals(remember)) {
                Cookie cookie = new Cookie("remember_user", username);
                cookie.setMaxAge(30 * 24 * 60 * 60);
                cookie.setPath("/");
                response.addCookie(cookie);
            }
            if ("ADMIN".equals(user.getRole())) {
                session.setAttribute("admin", true);
                session.setAttribute("teacher", true);
                return "redirect:/admin";
            } else if ("TEACHER".equals(user.getRole())) {
                session.setAttribute("teacher", true);
                return "redirect:/teacher";
            } else {
                session.setAttribute("student", true);
                return "redirect:/student";
            }
        }
        model.addAttribute("error", "Невірний логін або пароль");
        return "login";
    }
    @GetMapping("/logout")
    public String logout(HttpSession session, HttpServletResponse response) {
        session.invalidate();
        Cookie cookie = new Cookie("remember_user", "");
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
        return "redirect:/";
    }
}