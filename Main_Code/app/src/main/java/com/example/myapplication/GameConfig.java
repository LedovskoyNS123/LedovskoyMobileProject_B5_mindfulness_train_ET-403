package com.example.myapplication;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class GameConfig implements Serializable {
    public enum Difficulty {
        EASY("Легкий", 1.0f, 5),
        MEDIUM("Средний", 1.5f, 8),
        HARD("Сложный", 2.0f, 12),
        EXPERT("Эксперт", 2.5f, 15);
        
        private String name;
        private float speedMultiplier;
        private int defaultShapes;
        
        Difficulty(String name, float speedMultiplier, int defaultShapes) {
            this.name = name;
            this.speedMultiplier = speedMultiplier;
            this.defaultShapes = defaultShapes;
        }
        
        public String getName() {
            return name;
        }
        
        public float getSpeedMultiplier() {
            return speedMultiplier;
        }
        
        public int getDefaultShapes() {
            return defaultShapes;
        }
    }
    
    public enum GameMode {
        CLASSIC("Классический"),
        CUSTOM("Настраиваемый");
        
        private String name;
        
        GameMode(String name) {
            this.name = name;
        }
        
        public String getName() {
            return name;
        }
    }
    
    public enum GameType {
        FLYING("Летающие фигуры"),
        FIND_UNIQUE("Найти уникальную");
        
        private String name;
        
        GameType(String name) {
            this.name = name;
        }
        
        public String getName() {
            return name;
        }
    }
    
    private Difficulty difficulty;
    private GameMode gameMode;
    private GameType gameType;
    private Map<String, Integer> shapeCounts; 
    private int currentLevel;
    private long gameStartTime;
    
    public GameConfig() {
        this.difficulty = Difficulty.MEDIUM;
        this.gameMode = GameMode.CLASSIC;
        this.gameType = GameType.FLYING;
        this.shapeCounts = new HashMap<>();
        this.currentLevel = 1;
        this.gameStartTime = System.currentTimeMillis();
        initializeDefaultCounts();
    }
    
    private void initializeDefaultCounts() {
        
        String[] colors = {"RED", "BLUE", "GREEN", "YELLOW", "MAGENTA", "CYAN"};
        String[] types = {"CIRCLE", "SQUARE", "TRIANGLE"};
        
        for (String color : colors) {
            for (String type : types) {
                String key = color + "_" + type;
                shapeCounts.put(key, 0);
            }
        }
    }
    
    public void setShapeCount(String color, String type, int count) {
        String key = color + "_" + type;
        shapeCounts.put(key, count);
    }
    
    public int getShapeCount(String color, String type) {
        String key = color + "_" + type;
        return shapeCounts.getOrDefault(key, 0);
    }
    
    public Map<String, Integer> getAllShapeCounts() {
        return new HashMap<>(shapeCounts);
    }
    
    public Difficulty getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }
    
    public GameMode getGameMode() {
        return gameMode;
    }
    
    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
    }
    
    public int getCurrentLevel() {
        return currentLevel;
    }
    
    public void increaseLevel() {
        currentLevel++;
        
        Difficulty[] difficulties = Difficulty.values();
        int currentIndex = -1;
        for (int i = 0; i < difficulties.length; i++) {
            if (difficulties[i] == difficulty) {
                currentIndex = i;
                break;
            }
        }
        
        if (currentIndex >= 0 && currentIndex < difficulties.length - 1) {
            difficulty = difficulties[currentIndex + 1];
        }
    }
    
    public float getCurrentSpeedMultiplier() {
        
        return difficulty.getSpeedMultiplier() * (1.0f + (currentLevel - 1) * 0.1f);
    }
    
    public GameType getGameType() {
        return gameType;
    }
    
    public void setGameType(GameType gameType) {
        this.gameType = gameType;
    }
    
    public int getTotalShapesCount() {
        int total = 0;
        for (int count : shapeCounts.values()) {
            total += count;
        }
        return total;
    }
    
    public long getGameStartTime() {
        return gameStartTime;
    }
    
    public void resetGameStartTime() {
        this.gameStartTime = System.currentTimeMillis();
        this.currentLevel = 1;
    }
}

