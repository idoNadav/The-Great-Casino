package com.gth.casino;

import com.gth.casino.config.CasinoConfig;
import com.gth.casino.service.CasinoService;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

@SpringBootApplication
public class CasinoApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CasinoApplication.class, args);
    }
    
    @Bean
    public CommandLineRunner demo(TheGreatCasino theGreatCasino) {
        return args -> {
            System.out.println("\n=== Running Casino Demo ===");
            String[] actions = {
                "register,erezlevi,100",
                "deposit,erezlevi,10",
                "playSlots,erezlevi,5"
            };
            theGreatCasino.runCasino(actions);
            System.out.println("=== Demo Completed ===\n");
        };
    }
    
    @Component
    public static class TheGreatCasino {
        
        private final CasinoService casinoService;
        private final CasinoConfig casinoConfig;
        private Map<String, BiConsumer<String, BigDecimal>> commandHandlers;
        
        public TheGreatCasino(CasinoService casinoService, CasinoConfig casinoConfig) {
            this.casinoService = casinoService;
            this.casinoConfig = casinoConfig;
        }
        
        @PostConstruct
        public void init() {
            commandHandlers = new HashMap<>();
            
            String registerCmd = casinoConfig.getCommand("register");
            String depositCmd = casinoConfig.getCommand("deposit");
            String withdrawCmd = casinoConfig.getCommand("withdraw");
            String playBlackjackCmd = casinoConfig.getCommand("playBlackjack");
            String playSlotsCmd = casinoConfig.getCommand("playSlots");
            String playRouletteCmd = casinoConfig.getCommand("playRoulette");
            
            commandHandlers.put(registerCmd, casinoService::registerPlayer);
            
            commandHandlers.put(depositCmd, casinoService::deposit);
            
            commandHandlers.put(withdrawCmd, casinoService::withdraw);
            
            commandHandlers.put(playBlackjackCmd, (username, amount) -> 
                casinoService.playGame(username, casinoConfig.getGame("blackjack"), amount));
            
            commandHandlers.put(playSlotsCmd, (username, amount) -> 
                casinoService.playGame(username, casinoConfig.getGame("slots"), amount));
            
            commandHandlers.put(playRouletteCmd, (username, amount) -> 
                casinoService.playGame(username, casinoConfig.getGame("roulette"), amount));
        }
        
        public void runCasino(String[] actions) {
            if (actions == null || actions.length == 0) {
                return;
            }
            
            for (String action : actions) {
                if (action == null || action.trim().isEmpty()) {
                    continue;
                }
                
                try {
                    processAction(action.trim());
                } catch (Exception e) {
                    System.err.println("Error processing action '" + action + "': " + e.getMessage());
                    throw new RuntimeException("Failed to process action: " + action, e);
                }
            }
        }
        
        private void processAction(String action) {
            String[] parts = action.split(",");
            
            if (parts.length < 2) {
                throw new IllegalArgumentException("Invalid action format: " + action + 
                        ". Expected format: command,username,amount");
            }
            
            String command = parts[0].trim().toLowerCase();
            String username = parts[1].trim();
            
            BigDecimal amount = null;
            if (parts.length >= 3) {
                try {
                    amount = new BigDecimal(parts[2].trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid amount format: " + parts[2]);
                }
            }
            
            BiConsumer<String, BigDecimal> handler = commandHandlers.get(command);
            
            if (handler == null) {
                throw new IllegalArgumentException("Unknown command: " + command + 
                        ". Supported commands: " + String.join(", ", commandHandlers.keySet()));
            }
            
            if (amount == null) {
                throw new IllegalArgumentException("Command '" + command + "' requires an amount");
            }
            
            handler.accept(username, amount);
        }
    }
}
