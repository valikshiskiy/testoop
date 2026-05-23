package com.example.oopp.controller;

import com.example.oopp.model.*;
import com.example.oopp.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student")
@SessionAttributes({"sessionQuestions", "testStartTime"})
public class StudentController {
    private final TestService testService;
    private final ResultService resultService;
    private final AuditService auditService;

    public StudentController(TestService testService, ResultService resultService, AuditService auditService) {
        this.testService = testService;
        this.resultService = resultService;
        this.auditService = auditService;
    }
    @GetMapping
    public String studentDashboard(HttpSession session, Model model) {
        if (session.getAttribute("username") == null) return "redirect:/login";
        String username = (String) session.getAttribute("username");

        List<Test> activeTests = testService.findAll().stream()
                .filter(t -> !t.isArchived() && !t.isHidden())
                .collect(Collectors.toList());
        List<Result> myResults = resultService.getResultsByStudent(username);
        int maxScore = myResults.stream()
                .mapToInt(Result::getScore)
                .max()
                .orElse(0);
        model.addAttribute("tests", activeTests);
        model.addAttribute("myResults", myResults);
        model.addAttribute("maxScore", maxScore);

        return "student";
    }
    @GetMapping("/test/{id}")
    public String takeTest(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("username") == null) return "redirect:/login";
        Test test = testService.findById(id).orElseThrow();
        model.addAttribute("test", test);
        model.addAttribute("sessionQuestions", test.getQuestions());
        model.addAttribute("testStartTime", System.currentTimeMillis());
        return "test";
    }
    @PostMapping("/submit/{id}")
    public String submitTest(@PathVariable Long id,
                             @RequestParam Map<String, String> answers,
                             @ModelAttribute("sessionQuestions") List<Question> sessionQuestions,
                             @ModelAttribute("testStartTime") Long testStartTime,
                             HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        Test test = testService.findById(id).orElseThrow();
        List<Result.AnswerDetail> details = new ArrayList<>();
        int score = 0;
        String[] letters = {"а. ", "б. ", "в. ", "г. ", "д. "};
        for (int i = 0; i < sessionQuestions.size(); i++) {
            Question q = sessionQuestions.get(i);
            String rawAnswer = answers.getOrDefault("q" + i, "-1");
            int userAnswerIdx = Integer.parseInt(rawAnswer);
            int correctIdx = q.getCorrectAnswerIndex();
            boolean isCorrect = (userAnswerIdx == correctIdx);
            if (isCorrect) score++;
            String formattedCorrect = letters[correctIdx] + q.getOptions().get(correctIdx);
            String studentDisplay = (userAnswerIdx != -1)
                    ? letters[userAnswerIdx] + q.getOptions().get(userAnswerIdx)
                    : "Немає відповіді";
            details.add(new Result.AnswerDetail(
                    q.getText(),
                    studentDisplay,
                    formattedCorrect,
                    isCorrect
            ));
        }
        Result result = new Result(username, test.getTitle(), score, sessionQuestions.size());
        result.setDetails(details);
        result.setTimeSpentSeconds((System.currentTimeMillis() - testStartTime) / 1000);
        result.setMode("standard");
        resultService.save(result);
        model.addAttribute("result", result);
        return "results";
    }
    @GetMapping("/result/{id}")
    public String showResultDetails(@PathVariable Long id, Model model, HttpSession session) {
        if (session.getAttribute("username") == null) return "redirect:/login";
        Result result = resultService.getResultById(id);
        if (result == null) return "redirect:/student";
        model.addAttribute("result", result);
        return "result-details";
    }
    @PostMapping("/result/delete/{id}")
    public String deleteResult(@PathVariable("id") Long id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/student";
        }

        resultService.deleteResultById(id);
        return "redirect:/student";
    }

}