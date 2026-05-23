package com.example.oopp.service;

import com.example.oopp.model.Test;
import com.example.oopp.repository.TestRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TestService {
    private final TestRepository testRepository;

    public TestService(TestRepository testRepository) {
        this.testRepository = testRepository;
    }

    public List<Test> findAll() {
        return testRepository.findAll();
    }

    public Optional<Test> findById(Long id) {
        return testRepository.findById(id);
    }

    public void save(Test test) {
        testRepository.save(test);
    }

    public void deleteById(Long id) {
        testRepository.deleteById(id);
    }
    public List<Test> findAllActive() {
        return testRepository.findAll().stream()
                .filter(t -> !t.isArchived())
                .collect(Collectors.toList());
    }
}