package com.gth.casino.config;

import com.gth.casino.entity.Game;
import com.gth.casino.factory.GameRegistry;
import jakarta.annotation.PostConstruct;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class GameConfiguration {
    
    private final ApplicationContext applicationContext;
    private final GameRegistry gameRegistry;
    
    public GameConfiguration(ApplicationContext applicationContext, GameRegistry gameRegistry) {
        this.applicationContext = applicationContext;
        this.gameRegistry = gameRegistry;
    }
    
    @PostConstruct
    public void initializeGameRegistry() {
        Map<String, Game> gameBeans = applicationContext.getBeansOfType(Game.class);
        
        for (Map.Entry<String, Game> entry : gameBeans.entrySet()) {
            Game game = entry.getValue();
            String gameType = game.getGameType();
            
            Class<? extends Game> gameClass = game.getClass();
            gameRegistry.registerGame(gameType, gameClass);
            
            System.out.println("Registered game type: " + gameType + " (class: " + gameClass.getSimpleName() + ")");
        }
        
        System.out.println("Total games registered: " + gameRegistry.getRegisteredGameCount());
    }
}
