package com.gth.casino.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "casino")
public class CasinoConfig {
    
    private Map<String, String> commands;
    private Map<String, String> games;
    
    public Map<String, String> getCommands() {
        return commands;
    }
    
    public void setCommands(Map<String, String> commands) {
        this.commands = commands;
    }
    
    public Map<String, String> getGames() {
        return games;
    }
    
    public void setGames(Map<String, String> games) {
        this.games = games;
    }
    
    public String getCommand(String key) {
        return commands != null ? commands.get(key) : null;
    }
    
    public String getGame(String key) {
        return games != null ? games.get(key) : null;
    }
}
