package com.example.oopp.controller;

import com.example.oopp.model.Result;
import com.example.oopp.model.SystemSettings;
import com.example.oopp.model.Test;
import com.example.oopp.model.User;
import com.example.oopp.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final ResultService resultService;
    private final TestService testService;
    private final AuthService authService;
    private final AuditService auditService;
    private final ChatService chatService;

    public AdminController(ResultService resultService, TestService testService,
                           AuthService authService, AuditService auditService,
                           ChatService chatService) {
        this.resultService = resultService;
        this.testService = testService;
        this.authService = authService;
        this.auditService = auditService;
        this.chatService = chatService;
    }
    @GetMapping("/stats")
    public String stats(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        model.addAttribute("totalAttempts", resultService.getTotalAttempts());
        model.addAttribute("averageScore", String.format("%.1f", resultService.getAverageScorePercent()));
        model.addAttribute("testsCount", testService.findAll().size());
        model.addAttribute("attemptsByTest", resultService.getAttemptsByTest());
        model.addAttribute("successStats", resultService.getGlobalSuccessStats());
        model.addAttribute("difficultyRating", resultService.getDifficultyRating());
        return "admin-stats";
    }
    @GetMapping("/users")
    public String manageUsers(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        model.addAttribute("users", authService.findAll());
        return "admin-users";
    }
    @PostMapping("/create-user")
    public String createUser(@RequestParam String username, @RequestParam String password,
                             @RequestParam String role, HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        authService.register(username, password, role);
        auditService.log("Створено користувача: " + username);
        return "redirect:/admin/users";
    }
    @GetMapping("/block-user/{id}")
    public String blockUser(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        authService.toggleBlockUser(id);
        return "redirect:/admin/users";
    }
    @GetMapping("/delete-user/{id}")
    public String deleteUser(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        authService.deleteUser(id);
        return "redirect:/admin/users";
    }
    @GetMapping("/logs")
    public String viewLogs(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        model.addAttribute("logs", auditService.getLogs());
        return "admin-logs";
    }
    @GetMapping("/content")
    public String manageContent(@RequestParam(defaultValue = "false") boolean showArchived,
                                Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";

        List<Test> allTests = testService.findAll();
        model.addAttribute("tests", allTests);
        List<Test> studentViewTests = allTests.stream()
                .filter(t -> !t.isArchived() && !t.isHidden())
                .collect(Collectors.toList());
        model.addAttribute("studentTests", studentViewTests);
        model.addAttribute("showArchived", showArchived);
        return "admin-content";
    }
    @GetMapping("/reset-password/{id}")
    public String resetPassword(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        authService.resetPassword(id);
        auditService.log("Скинуто пароль для користувача з ID: " + id);
        return "redirect:/admin/users";
    }
    @GetMapping("/test/archive/{id}")
    public String archiveTest(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        testService.findById(id).ifPresent(test -> {
            test.setArchived(!test.isArchived());
            testService.save(test);
            String status = test.isArchived() ? "архівовано" : "активовано";
            auditService.log("Тест '" + test.getTitle() + "' " + status);
        });
        return "redirect:/admin/content";
    }
    @PostMapping("/test/set-category")
    public String setCategory(@RequestParam Long testId, @RequestParam String category, HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        testService.findById(testId).ifPresent(test -> {
            test.setCategory(category);
            testService.save(test);
            auditService.log("Змінено категорію тесту '" + test.getTitle() + "' на: " + category);
        });
        return "redirect:/admin/content";
    }
    @GetMapping("/settings/toggle-chat")
    public String toggleChat(HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        SystemSettings.chatEnabled = !SystemSettings.chatEnabled;
        auditService.log("Статус чату змінено. Тепер: " + (SystemSettings.chatEnabled ? "Активний" : "Вимкнено"));
        return "redirect:/admin/stats";
    }
    @GetMapping("/settings/maintenance")
    public String toggleMaintenance(HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        SystemSettings.maintenanceMode = !SystemSettings.maintenanceMode;
        auditService.log("Режим технічних робіт змінено. Тепер: " + (SystemSettings.maintenanceMode ? "Увімкнено" : "Вимкнено"));
        return "redirect:/admin/stats";
    }
    @GetMapping("/sessions/terminate-all")
    public String terminateAllSessions(HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        authService.invalidateAllSessions();
        auditService.log("Всі поточні сесії користувачів були примусово завершені.");
        return "redirect:/admin/stats";
    }
    @GetMapping("/chat/clear")
    public String clearChat(HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        chatService.clearAllMessages();
        auditService.log("Історія загального чату була повністю очищена.");
        return "redirect:/admin/stats";
    }
    @GetMapping("")
    public String adminHub(HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        return "admin-hub";
    }
    @ModelAttribute("currentUri")
    public String getCurrentUri(jakarta.servlet.http.HttpServletRequest request) {
        return request.getRequestURI();
    }
    @GetMapping("/users/{username}")
    public String viewUserDetailsAdmin(@PathVariable("username") String username, HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        User user = authService.findAll().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst().orElse(null);

        if (user == null) return "redirect:/admin/users";

        // Отримуємо результати
        List<Result> userResults = resultService.getResultsByStudent(username);

        model.addAttribute("targetUser", user);
        model.addAttribute("results", userResults);
        double avg = userResults.stream()
                .filter(r -> r.getTotalQuestions() > 0)
                .mapToDouble(r -> (double) r.getScore() / r.getTotalQuestions() * 100)
                .average().orElse(0);
        model.addAttribute("averageScore", String.format("%.1f", avg));

        return "user-details";
    }

    @PostMapping("/users/{username}/delete-result/{resultId}")
    public String deleteResultAdmin(@PathVariable("username") String username,
                                    @PathVariable("resultId") Long resultId,
                                    HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";

        resultService.deleteResultById(resultId);
        auditService.log("Адміністратор видалив результат тесту (ID: " + resultId + ") студента " + username);

        return "redirect:/admin/users/" + username;
    }
    @PostMapping("/delete-admin/{id}")
    public String deleteAdminSecure(@PathVariable Long id,
                                    @RequestParam("adminPassword") String adminPassword,
                                    HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";

        // 1. Отримуємо логін адміністратора, який зараз онлайн
        String currentUsername = (String) session.getAttribute("username");

        // 2. Звіряємо введений пароль з його реальним паролем у базі
        User verifiedAdmin = authService.login(currentUsername, adminPassword);

        // 3. Якщо пароль не підійшов — скасовуємо дію і повертаємо помилку
        if (verifiedAdmin == null) {
            return "redirect:/admin/users?error=wrong_password";
        }

        // 4. Якщо все добре — видаляємо
        authService.deleteUser(id);
        auditService.log("Захищене видалення: видалено адміністратора з ID " + id);

        return "redirect:/admin/users";
    }
}