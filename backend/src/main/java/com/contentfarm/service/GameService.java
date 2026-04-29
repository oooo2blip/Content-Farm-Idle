package com.contentfarm.service;

import com.contentfarm.entity.GameState;
import com.contentfarm.entity.ProductionUnit;
import com.contentfarm.entity.ProductionUnit.UnitType;
import com.contentfarm.repository.GameStateRepository;
import com.contentfarm.repository.ProductionUnitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GameService {
    
    private static final double COST_MULTIPLIER = 1.15;
    private static final double HEAT_DECAY_RATE = 0.995;
    private static final double CLICK_INCREMENT = 1.0;
    private static final long OFFLINE_THRESHOLD_SECONDS = 60;
    private static final long MAX_ONLINE_UPDATE_SECONDS = 2;
    private static final double OFFLINE_EARNINGS_MULTIPLIER = 0.5;
    
    @Autowired
    private GameStateRepository gameStateRepository;
    
    @Autowired
    private ProductionUnitRepository productionUnitRepository;
    
    private GameState getOrCreateGameState() {
        return gameStateRepository.findAll().stream().findFirst().orElseGet(() -> {
            GameState state = new GameState();
            initializeProductionUnits();
            return gameStateRepository.save(state);
        });
    }
    
    private void initializeProductionUnits() {
        if (productionUnitRepository.count() == 0) {
            productionUnitRepository.save(new ProductionUnit(UnitType.SHORT, 0.1, 10.0));
            productionUnitRepository.save(new ProductionUnit(UnitType.LONG, 1.0, 100.0));
            productionUnitRepository.save(new ProductionUnit(UnitType.TOPIC, 10.0, 1000.0));
        }
    }
    
    private double getMultiplier(double heat) {
        return 1.0 + heat / 100.0;
    }
    
    private double calculateTotalOutput() {
        List<ProductionUnit> units = productionUnitRepository.findAll();
        return units.stream()
                .mapToDouble(unit -> unit.getCount() * unit.getBaseOutput())
                .sum();
    }
    
    @Transactional
    public Map<String, Object> getGameState() {
        GameState state = getOrCreateGameState();
        List<ProductionUnit> units = productionUnitRepository.findAll();
        
        Map<String, Object> result = new HashMap<>();
        result.put("contentPoints", state.getContentPoints());
        result.put("heat", state.getHeat());
        result.put("multiplier", getMultiplier(state.getHeat()));
        result.put("totalOutput", calculateTotalOutput());
        result.put("lastActiveTime", state.getLastActiveTime());
        
        List<Map<String, Object>> unitList = units.stream().map(unit -> {
            Map<String, Object> unitMap = new HashMap<>();
            unitMap.put("type", unit.getType().toString().toLowerCase());
            unitMap.put("count", unit.getCount());
            unitMap.put("baseOutput", unit.getBaseOutput());
            unitMap.put("cost", Math.ceil(unit.getCost()));
            return unitMap;
        }).toList();
        result.put("productionUnits", unitList);
        
        return result;
    }
    
    @Transactional
    public Map<String, Object> clickContent() {
        GameState state = getOrCreateGameState();
        double multiplier = getMultiplier(state.getHeat());
        state.setContentPoints(state.getContentPoints() + CLICK_INCREMENT * multiplier);
        state.setLastActiveTime(LocalDateTime.now());
        gameStateRepository.save(state);
        return getGameState();
    }
    
    @Transactional
    public Map<String, Object> buyProductionUnit(String unitType) {
        GameState state = getOrCreateGameState();
        UnitType type = UnitType.valueOf(unitType.toUpperCase());
        
        ProductionUnit unit = productionUnitRepository.findByType(type)
                .orElseThrow(() -> new IllegalArgumentException("Invalid unit type: " + unitType));
        
        if (state.getContentPoints() >= unit.getCost()) {
            state.setContentPoints(state.getContentPoints() - unit.getCost());
            unit.setCount(unit.getCount() + 1);
            unit.setCost(unit.getCost() * COST_MULTIPLIER);
            
            productionUnitRepository.save(unit);
            state.setLastActiveTime(LocalDateTime.now());
            gameStateRepository.save(state);
        }
        
        return getGameState();
    }
    
    @Transactional
    public Map<String, Object> convertToHeat(double amount) {
        GameState state = getOrCreateGameState();
        
        if (state.getContentPoints() >= amount && amount > 0) {
            state.setContentPoints(state.getContentPoints() - amount);
            state.setHeat(state.getHeat() + amount);
            state.setLastActiveTime(LocalDateTime.now());
            gameStateRepository.save(state);
        }
        
        return getGameState();
    }
    
    @Transactional
    public Map<String, Object> updateGame() {
        GameState state = getOrCreateGameState();
        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(state.getLastActiveTime(), now);
        long secondsPassed = duration.getSeconds();
        
        if (secondsPassed > 0) {
            long actualSeconds = Math.min(secondsPassed, MAX_ONLINE_UPDATE_SECONDS);
            
            double totalOutput = calculateTotalOutput();
            double multiplier = getMultiplier(state.getHeat());
            
            double pointsGained = totalOutput * multiplier * actualSeconds;
            state.setContentPoints(state.getContentPoints() + pointsGained);
            
            double heatDecayFactor = Math.pow(HEAT_DECAY_RATE, actualSeconds);
            double newHeat = state.getHeat() * heatDecayFactor;
            state.setHeat(newHeat);
            
            state.setLastActiveTime(now);
            gameStateRepository.save(state);
        }
        
        return getGameState();
    }
    
    @Transactional
    public Map<String, Object> calculateOfflineEarnings() {
        GameState state = getOrCreateGameState();
        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(state.getLastActiveTime(), now);
        long secondsPassed = duration.getSeconds();
        
        Map<String, Object> result = new HashMap<>();
        
        if (secondsPassed > OFFLINE_THRESHOLD_SECONDS) {
            double totalOutput = calculateTotalOutput();
            double multiplier = getMultiplier(state.getHeat());
            
            double pointsGained = totalOutput * multiplier * secondsPassed * OFFLINE_EARNINGS_MULTIPLIER;
            double newHeat = state.getHeat() * Math.pow(HEAT_DECAY_RATE, secondsPassed);
            
            state.setContentPoints(state.getContentPoints() + pointsGained);
            state.setHeat(newHeat);
            state.setLastActiveTime(now);
            gameStateRepository.save(state);
            
            result.put("offlineEarnings", pointsGained);
            result.put("secondsOffline", secondsPassed);
            result.put("hasOfflineEarnings", true);
        } else {
            result.put("hasOfflineEarnings", false);
        }
        
        result.putAll(getGameState());
        return result;
    }
}
