package com.contentfarm.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class GameState {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Double contentPoints = 0.0;
    private Double heat = 0.0;
    private LocalDateTime lastActiveTime;
    
    public GameState() {
        this.lastActiveTime = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Double getContentPoints() {
        return contentPoints;
    }
    
    public void setContentPoints(Double contentPoints) {
        this.contentPoints = contentPoints;
    }
    
    public Double getHeat() {
        return heat;
    }
    
    public void setHeat(Double heat) {
        this.heat = heat;
    }
    
    public LocalDateTime getLastActiveTime() {
        return lastActiveTime;
    }
    
    public void setLastActiveTime(LocalDateTime lastActiveTime) {
        this.lastActiveTime = lastActiveTime;
    }
}
