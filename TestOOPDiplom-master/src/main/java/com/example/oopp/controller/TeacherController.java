package com.example.oopp.controller;

import com.example.oopp.model.*;
import com.example.oopp.repository.UserRepository;
import com.example.oopp.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/teacher")
public class TeacherController {
    private final TestService testService;
    private final ResultService resultService;
    private final UserRepository userRepository;

    public TeacherController(TestService testService, ResultService resultService, UserRepository userRepository) {
        this.testService = testService;
        this.resultService = resultService;
        this.userRepository = userRepository;
    }
    private boolean isTeacher(HttpSession session) {
        return session.getAttribute("teacher") != null || session.getAttribute("admin") != null;
    }

    @GetMapping
    public String teacherDashboard(@RequestParam(defaultValue = "false") boolean showArchived,
                                   HttpSession session, Model model) {
        if (!isTeacher(session)) return "redirect:/login";
        List<Test> tests = testService.findAll().stream()
                .filter(t -> showArchived || !t.isArchived())
                .collect(Collectors.toList());
        model.addAttribute("tests", tests);
        model.addAttribute("showArchived", showArchived);
        model.addAttribute("results", resultService.findAll());
        return "teacher";
    }
    @PostMapping("/test/archive/{id}")
    public String archiveTest(@PathVariable Long id, HttpSession session) {
        if (!isTeacher(session)) return "redirect:/login";
        testService.findById(id).ifPresent(t -> {
            t.setArchived(true);
            testService.save(t);
        });
        return "redirect:/teacher";
    }
    @PostMapping("/test/unarchive/{id}")
    public String unarchiveTest(@PathVariable Long id, HttpSession session) {
        if (!isTeacher(session)) return "redirect:/login";
        testService.findById(id).ifPresent(t -> {
            t.setArchived(false);
            testService.save(t);
        });
        return "redirect:/teacher?showArchived=true";
    }
    @PostMapping("/test/toggle-visibility/{id}")
    public String toggleVisibility(@PathVariable Long id, HttpSession session) {
        if (!isTeacher(session)) return "redirect:/login";
        testService.findById(id).ifPresent(t -> {
            t.setHidden(!t.isHidden());
            testService.save(t);
        });
        return "redirect:/teacher";
    }
    @GetMapping("/test/new")
    public String showCreateForm(HttpSession session, Model model) {
        if (!isTeacher(session)) return "redirect:/login";
        model.addAttribute("test", new Test());
        return "create-test";
    }
    @GetMapping("/test/edit/{id}")
    public String showEditForm(@PathVariable Long id, HttpSession session, Model model) {
        if (!isTeacher(session)) return "redirect:/login";
        testService.findById(id).ifPresent(t -> model.addAttribute("test", t));
        return "create-test";
    }
    @PostMapping("/test/save")
    public String saveTest(HttpSession session, @ModelAttribute Test test) {
        if (!isTeacher(session)) return "redirect:/login";
        testService.save(test);
        return "redirect:/teacher";
    }
    @GetMapping("/test/delete/{id}")
    public String deleteTest(HttpSession session, @PathVariable Long id) {
        if (!isTeacher(session)) return "redirect:/login";
        testService.deleteById(id);
        return "redirect:/teacher";
    }
    @GetMapping("/user-stats/{username}")
    public String viewUserStats(@PathVariable String username, HttpSession session, Model model) {
        if (!isTeacher(session)) return "redirect:/login";
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return "redirect:/teacher?error=not_found";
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
    @GetMapping("/result/{id}")
    public String viewResultDetails(@PathVariable Long id, Model model, HttpSession session) {
        if (!isTeacher(session)) return "redirect:/login";
        Result result = resultService.getResultById(id);
        if (result == null) return "redirect:/teacher";
        model.addAttribute("result", result);
        return "result-details";
    }
    @Autowired
    private GeneratorService aiService;
    @GetMapping("/test/generate-ai")
    public String generateAiTest(@RequestParam String topic, HttpSession session) {
        if (session.getAttribute("teacher") == null) return "redirect:/login";
        try {
            List<Question> aiQuestions = aiService.generateQuestions(topic, 5);
            Test newTest = new Test();
            newTest.setTitle("Тест: " + topic);
            newTest.setCategory(topic);
            newTest.setQuestions(aiQuestions);
            testService.save(newTest);
        } catch (Exception e) {
            return "redirect:/teacher?error=ai_failed";
        }
        return "redirect:/teacher";
    }
    @GetMapping("/students")
    public String listStudents(HttpSession session, Model model) {
        if (session.getAttribute("teacher") == null && session.getAttribute("admin") == null) {
            return "redirect:/login";
        }
        List<User> students = userRepository.findAll().stream()
                .filter(u -> "STUDENT".equals(u.getRole()))
                .collect(Collectors.toList());
        model.addAttribute("students", students);
        return "teacher-students";
    }
    @PostMapping("/user-stats/{username}/delete-result/{resultId}")
    public String deleteResultTeacher(@PathVariable("username") String username,
                                      @PathVariable("resultId") Long resultId,
                                      HttpSession session) {
        if (!isTeacher(session)) return "redirect:/login";

        resultService.deleteResultById(resultId);
        return "redirect:/teacher/user-stats/" + username;
    }
}