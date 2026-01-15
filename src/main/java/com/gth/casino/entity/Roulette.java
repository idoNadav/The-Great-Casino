package com.gth.casino.entity;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class Roulette extends Game {
    
    public Roulette() {
        super("Roulette");
    }
    
    public void spin() {
        System.out.println("Spinning wheel");
    }
    
    @Override
    protected void performGameAction(Player player, BigDecimal betAmount) {
        spin();
        
        boolean isEven = betAmount.remainder(BigDecimal.valueOf(2)).compareTo(BigDecimal.ZERO) == 0;
        
        if (isEven) {
            player.win(betAmount.multiply(BigDecimal.valueOf(2)));
        }
    }
}
