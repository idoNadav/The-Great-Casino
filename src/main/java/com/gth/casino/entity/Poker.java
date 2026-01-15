package com.gth.casino.entity;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class Poker extends Game {
    
    public Poker() {
        super("Poker");
    }
    
    public void dealCards() {
        System.out.println("Dealing cards");
    }
    
    public void showFlop() {
        System.out.println("Showing the flop");
    }
    
    @Override
    protected void performGameAction(Player player, BigDecimal betAmount) {
        dealCards();
        showFlop();
        
        boolean isEven = betAmount.remainder(BigDecimal.valueOf(2)).compareTo(BigDecimal.ZERO) == 0;
        
        if (isEven) {
            player.win(betAmount.multiply(BigDecimal.valueOf(2)));
        }
    }
}
