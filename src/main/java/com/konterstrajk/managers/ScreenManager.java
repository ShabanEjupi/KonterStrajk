package com.konterstrajk.managers;

import com.konterstrajk.KonterStrajkGame;
import com.konterstrajk.screens.*;

/**
 * Menaxher për ekranet e lojës
 * Screen manager for handling screen transitions and state
 */
public class ScreenManager {
    private KonterStrajkGame game;
    
    public ScreenManager(KonterStrajkGame game) {
        this.game = game;
    }
    
    /**
     * Krijon dhe ndërron në MenuScreen
     * Creates and switches to MenuScreen
     */
    public void showMenu() {
        game.setScreen(new MenuScreen(game));
    }
    
    /**
     * Krijon dhe ndërron në GameScreen
     * Creates and switches to GameScreen
     */
    public void showGame() {
        game.setScreen(new GameScreen(game));
    }
    
    /**
     * Krijon dhe ndërron në PauseScreen
     * Creates and switches to PauseScreen
     */
    public void showPause(GameScreen gameScreen) {
        game.setScreen(new PauseScreen(game, gameScreen));
    }
    
    /**
     * Krijon dhe ndërron në GameOverScreen
     * Creates and switches to GameOverScreen
     */
    public void showGameOver() {
        game.setScreen(new GameOverScreen(game));
    }
    
    /**
     * Krijon dhe ndërron në GameOverScreen me detaje
     * Creates and switches to GameOverScreen with details
     */
    public void showGameOver(String reason, int score, float timeAlive) {
        game.setScreen(new GameOverScreen(game, reason, score, timeAlive));
    }
    
    /**
     * Shfaq ekranin e cilësimeve (në të ardhmen)
     * Show settings screen (future implementation)
     */
    public void showSettings() {
        // TODO: Implement SettingsScreen
        game.setScreen(new MenuScreen(game)); // Fallback to menu for now
    }
    
    /**
     * Dal nga aplikacioni
     * Exit the application
     */
    public void exitGame() {
        com.badlogic.gdx.Gdx.app.exit();
    }
}
