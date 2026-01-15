package com.gth.casino.entity;

import java.math.BigDecimal;

public abstract class Game {
    
    protected String gameType;
    
    protected Game(String gameType) {
        this.gameType = gameType;
    }
    
    public String getGameType() {
        return gameType;
    }
    
    public boolean validate(Player player, BigDecimal betAmount) {
        boolean hasEnough = player.hasEnoughBalance(betAmount);
        if (hasEnough) {
            System.out.println(gameType + " validation passed");
        } else {
            System.out.println(gameType + " validation failed");
        }
        return hasEnough;
    }
    
    public void bet(Player player, BigDecimal betAmount) {
        player.bet(betAmount);
    }
    
    protected abstract void performGameAction(Player player, BigDecimal betAmount);
    
    public void play(Player player, BigDecimal betAmount) {
        if (!validate(player, betAmount)) {
            return;
        }
        
        bet(player, betAmount);
        performGameAction(player, betAmount);
        
        System.out.println("Finished round " + gameType + " for player " + 
                          player.getUsername() + ", current balance: " + player.getBalance());
    }
}
