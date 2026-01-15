package com.gth.casino.entity;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class Slots extends Game {
    
    public Slots() {
        super("Slots");
    }
    
    public void start() {
        System.out.println("Spinning the reels");
    }
    
    @Override
    protected void performGameAction(Player player, BigDecimal betAmount) {
        start();
        
        boolean isEven = betAmount.remainder(BigDecimal.valueOf(2)).compareTo(BigDecimal.ZERO) == 0;
        
        if (isEven) {
            player.win(betAmount.multiply(BigDecimal.valueOf(2)));
        }
    }
}
