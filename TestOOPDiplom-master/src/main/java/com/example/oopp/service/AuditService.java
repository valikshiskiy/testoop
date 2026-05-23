package com.example.oopp.service;

import com.example.oopp.model.AuditLog;
import com.example.oopp.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }
    public void log(String action) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        AuditLog newEntry = new AuditLog(action, timestamp);
        auditLogRepository.save(newEntry);
    }
    public List<String> getLogs() {
        return auditLogRepository.findAll().stream()
                .map(log -> "[" + log.getTimestamp() + "] " + log.getAction())
                .collect(Collectors.toList());
    }
}