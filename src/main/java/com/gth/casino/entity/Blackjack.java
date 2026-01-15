package com.gth.casino.entity;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class Blackjack extends Game {
    
    public Blackjack() {
        super("Blackjack");
    }
    
    public void shuffle() {
        System.out.println("Shuffling deck");
    }
    
    public void draw() {
        System.out.println("Drawing cards");
    }
    
    @Override
    protected void performGameAction(Player player, BigDecimal betAmount) {
        shuffle();
        draw();
        
        boolean isEven = betAmount.remainder(BigDecimal.valueOf(2)).compareTo(BigDecimal.ZERO) == 0;
        
        if (isEven) {
            player.win(betAmount.multiply(BigDecimal.valueOf(2)));
        }
    }
}
