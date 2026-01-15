package com.gth.casino.factory;

import com.gth.casino.entity.Game;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class GameFactoryImpl implements GameFactory {
    
    private final GameRegistry gameRegistry;
    
    public GameFactoryImpl(GameRegistry gameRegistry) {
        this.gameRegistry = gameRegistry;
    }
    
    @Override
    public Game createGame(String gameType) {
        if (gameType == null || gameType.trim().isEmpty()) {
            throw new IllegalArgumentException("Game type cannot be null or empty");
        }
        
        return gameRegistry.getGame(gameType);
    }
    
    @Override
    public boolean isGameTypeSupported(String gameType) {
        if (gameType == null || gameType.trim().isEmpty()) {
            return false;
        }
        return gameRegistry.isGameTypeRegistered(gameType);
    }
    
    @Override
    public String[] getSupportedGameTypes() {
        Set<String> types = gameRegistry.getSupportedGameTypes();
        return types.toArray(new String[0]);
    }
}
