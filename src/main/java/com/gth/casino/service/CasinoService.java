package com.gth.casino.service;

import com.gth.casino.entity.Game;
import com.gth.casino.entity.Player;
import com.gth.casino.factory.GameFactory;
import com.gth.casino.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Transactional
public class CasinoService {
    
    private final PlayerRepository playerRepository;
    private final GameFactory gameFactory;
    
    public CasinoService(PlayerRepository playerRepository, GameFactory gameFactory) {
        this.playerRepository = playerRepository;
        this.gameFactory = gameFactory;
    }
    
    public Player registerPlayer(String username, BigDecimal initialBalance) {
        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        
        if (playerRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username '" + username + "' already exists");
        }
        
        Player player = new Player(username, initialBalance);
        return playerRepository.save(player);
    }
    
    public Player deposit(String username, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Deposit amount cannot be negative");
        }
        
        Player player = getPlayerByUsername(username);
        player.deposit(amount);
        return playerRepository.save(player);
    }
    
    public Player withdraw(String username, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Withdraw amount cannot be negative");
        }
        
        Player player = getPlayerByUsername(username);
        player.withdraw(amount);
        return playerRepository.save(player);
    }
    
    public Player playGame(String username, String gameType, BigDecimal betAmount) {
        if (betAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Bet amount must be greater than zero");
        }
        
        Player player = getPlayerByUsername(username);
        Game game = gameFactory.createGame(gameType);
        game.play(player, betAmount);
        return playerRepository.save(player);
    }
    
    private Player getPlayerByUsername(String username) {
        Optional<Player> playerOpt = playerRepository.findByUsername(username);
        if (playerOpt.isEmpty()) {
            throw new IllegalArgumentException("Player with username '" + username + "' not found");
        }
        return playerOpt.get();
    }
    
    public boolean isGameTypeSupported(String gameType) {
        return gameFactory.isGameTypeSupported(gameType);
    }
}
