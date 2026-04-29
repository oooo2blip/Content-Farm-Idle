package com.contentfarm.controller;

import com.contentfarm.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "*")
public class GameController {
    
    @Autowired
    private GameService gameService;
    
    @GetMapping("/state")
    public Map<String, Object> getGameState() {
        return gameService.getGameState();
    }
    
    @PostMapping("/click")
    public Map<String, Object> clickContent() {
        return gameService.clickContent();
    }
    
    @PostMapping("/buy/{unitType}")
    public Map<String, Object> buyProductionUnit(@PathVariable String unitType) {
        return gameService.buyProductionUnit(unitType);
    }
    
    @PostMapping("/convert-heat")
    public Map<String, Object> convertToHeat(@RequestParam double amount) {
        return gameService.convertToHeat(amount);
    }
    
    @PostMapping("/update")
    public Map<String, Object> updateGame() {
        return gameService.updateGame();
    }
    
    @PostMapping("/offline-earnings")
    public Map<String, Object> calculateOfflineEarnings() {
        return gameService.calculateOfflineEarnings();
    }
}
