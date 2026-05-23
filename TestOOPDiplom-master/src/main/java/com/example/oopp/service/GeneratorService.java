package com.example.oopp.service;

import com.example.oopp.model.Question;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GeneratorService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Question> generateQuestions(String topic, int count) throws Exception {
        ClassPathResource resource = new ClassPathResource("questions.json");
        InputStream inputStream = resource.getInputStream();
        List<Map<String, Object>> allData = objectMapper.readValue(inputStream,
                new TypeReference<List<Map<String, Object>>>() {});
        List<Map<String, Object>> topicQuestions = allData.stream()
                .filter(q -> q.get("category").toString().toLowerCase().contains(topic.toLowerCase()))
                .collect(Collectors.toList());
        List<Map<String, Object>> finalSelection = new ArrayList<>(topicQuestions);
        if (finalSelection.size() < count) {
            List<Map<String, Object>> remaining = new ArrayList<>(allData);
            remaining.removeAll(topicQuestions);
            Collections.shuffle(remaining);
            finalSelection.addAll(remaining.stream().limit(count - finalSelection.size()).collect(Collectors.toList()));
        }
        Collections.shuffle(finalSelection);
        List<Map<String, Object>> limitedSelection = finalSelection.stream()
                .limit(count)
                .collect(Collectors.toList());
        return limitedSelection.stream().map(data -> {
            Question q = new Question();
            q.setText((String) data.get("text"));
            q.setOptions((List<String>) data.get("options"));
            q.setCorrectAnswerIndex((Integer) data.get("correctAnswerIndex"));
            return q;
        }).collect(Collectors.toList());
    }
}