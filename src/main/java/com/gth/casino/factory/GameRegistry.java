package com.gth.casino.factory;

import com.gth.casino.entity.Game;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GameRegistry {
    
    private final Map<String, Class<? extends Game>> gameClasses = new ConcurrentHashMap<>();
    
    public void registerGame(String gameType, Class<? extends Game> gameClass) {
        gameClasses.put(gameType.toLowerCase(), gameClass);
    }
    
    public Game getGame(String gameType) {
        String normalizedType = gameType.toLowerCase();
        Class<? extends Game> gameClass = gameClasses.get(normalizedType);
        
        if (gameClass == null) {
            throw new IllegalArgumentException("Game type '" + gameType + "' is not supported. " +
                    "Supported types: " + getSupportedGameTypes());
        }
        
        try {
            return gameClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create game instance for type: " + gameType, e);
        }
    }
    
    public boolean isGameTypeRegistered(String gameType) {
        return gameClasses.containsKey(gameType.toLowerCase());
    }
    
    public Set<String> getSupportedGameTypes() {
        return new HashSet<>(gameClasses.keySet());
    }
    
    public int getRegisteredGameCount() {
        return gameClasses.size();
    }
}
