package com.gth.casino.factory;

import com.gth.casino.entity.Game;

public interface GameFactory {
    
    Game createGame(String gameType);
    
    boolean isGameTypeSupported(String gameType);
    
    String[] getSupportedGameTypes();
}
