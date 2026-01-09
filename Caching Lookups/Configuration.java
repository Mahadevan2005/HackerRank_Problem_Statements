package com.example.config.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "configurations")
public class Configuration {
    
    @Id
    @Column(name = "config_key")
    private String key;
    
    @Column(name = "config_value", nullable = false)
    private String value;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public Configuration() {}

    public Configuration(String key, String value) {
        this.key = key;
        this.value = value;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}