package com.contentfarm.entity;

import jakarta.persistence.*;

@Entity
public class ProductionUnit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    private UnitType type;
    
    private Integer count = 0;
    private Double baseOutput;
    private Double cost;
    private Double baseCost;
    
    public enum UnitType {
        SHORT, LONG, TOPIC
    }
    
    public ProductionUnit() {}
    
    public ProductionUnit(UnitType type, Double baseOutput, Double baseCost) {
        this.type = type;
        this.baseOutput = baseOutput;
        this.baseCost = baseCost;
        this.cost = baseCost;
        this.count = 0;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public UnitType getType() {
        return type;
    }
    
    public void setType(UnitType type) {
        this.type = type;
    }
    
    public Integer getCount() {
        return count;
    }
    
    public void setCount(Integer count) {
        this.count = count;
    }
    
    public Double getBaseOutput() {
        return baseOutput;
    }
    
    public void setBaseOutput(Double baseOutput) {
        this.baseOutput = baseOutput;
    }
    
    public Double getCost() {
        return cost;
    }
    
    public void setCost(Double cost) {
        this.cost = cost;
    }
    
    public Double getBaseCost() {
        return baseCost;
    }
    
    public void setBaseCost(Double baseCost) {
        this.baseCost = baseCost;
    }
}
