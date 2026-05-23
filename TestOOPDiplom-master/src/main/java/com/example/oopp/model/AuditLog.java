package com.example.oopp.model;

import jakarta.persistence.*;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;
    private String timestamp;

    public AuditLog() {}

    public AuditLog(String action, String timestamp) {
        this.action = action;
        this.timestamp = timestamp;
    }
    public Long getId() { return id; }
    public String getAction() { return action; }
    public String getTimestamp() { return timestamp; }

    public void setAction(String action) { this.action = action; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}