package com.example.oopp.service;

import com.example.oopp.model.Result;
import com.example.oopp.repository.ResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ResultService {

    @Autowired
    private ResultRepository resultRepository;

    public List<Result> findAll() {
        return resultRepository.findAll();
    }

    public void save(Result result) {
        resultRepository.save(result);
    }

    public List<Result> findByUser(com.example.oopp.model.User user) {
        return resultRepository.findByStudentName(user.getUsername());
    }

    public List<Result> getResultsByStudent(String username) {
        return resultRepository.findByStudentName(username);
    }

    public Result getResultById(Long id) {
        return resultRepository.findById(id).orElse(null);
    }
    public void deleteResultById(Long id) {
        resultRepository.deleteById(id);
    }

    public int getTotalAttempts() {
        return (int) resultRepository.count();
    }

    public double getAverageScorePercent() {
        List<Result> allResults = resultRepository.findAll();
        if (allResults.isEmpty()) return 0;

        double totalPercent = allResults.stream()
                .filter(r -> r.getTotalQuestions() > 0)
                .mapToDouble(r -> ((double) r.getScore() / r.getTotalQuestions()) * 100.0)
                .sum();
        return totalPercent / allResults.size();
    }

    public Map<String, Long> getAttemptsByTest() {
        return resultRepository.findAll().stream()
                .collect(Collectors.groupingBy(Result::getTestTitle, Collectors.counting()));
    }

    public Map<String, Long> getGlobalSuccessStats() {
        List<Result> allResults = resultRepository.findAll();
        long successful = allResults.stream()
                .filter(r -> r.getTotalQuestions() > 0 && ((double) r.getScore() / r.getTotalQuestions()) >= 0.6)
                .count();
        long failed = allResults.size() - successful;

        Map<String, Long> stats = new HashMap<>();
        stats.put("Успішно", successful);
        stats.put("Нездано", failed);
        return stats;
    }
    public Map<String, Double> getDifficultyRating() {
        List<Result> allResults = resultRepository.findAll();

        return allResults.stream()
                .filter(r -> r.getTotalQuestions() > 0)
                .collect(Collectors.groupingBy(
                        Result::getTestTitle,
                        Collectors.averagingDouble(r -> ((double) r.getScore() / r.getTotalQuestions()) * 100.0)
                ));
    }
}