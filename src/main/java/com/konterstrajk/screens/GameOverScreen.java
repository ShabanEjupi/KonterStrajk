package com.konterstrajk.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.konterstrajk.KonterStrajkGame;

/**
 * Ekrani i fundit të lojës
 * Game over screen with restart/menu options
 */
public class GameOverScreen extends BaseScreen {
    private String[] gameOverOptions = {
























        
        "Luaj Përsëri",  // Play Again
        "Menu Kryesore", // Main Menu
        "Dalje"          // Exit
    };
    
    private int selectedOption = 0;
    private String gameOverReason = "Ke humbur!"; // You lost!
    private int score = 0;
    private float timeAlive = 0;
    
    public GameOverScreen(KonterStrajkGame game) {
        super(game);
    }
    
    public GameOverScreen(KonterStrajkGame game, String reason, int score, float timeAlive) {
        super(game);
        this.gameOverReason = reason;
        this.score = score;
        this.timeAlive = timeAlive;
    }
    
    @Override
    public void show() {
        super.show();
        selectedOption = 0;
        Gdx.input.setCursorCatched(false);
    }
    
    @Override
    public void update(float deltaTime) {
        // Handle game over menu navigation
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            selectedOption--;
            if (selectedOption < 0) {
                selectedOption = gameOverOptions.length - 1;
            }
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            selectedOption++;
            if (selectedOption >= gameOverOptions.length) {
                selectedOption = 0;
            }
        }
        
        // Handle menu selection
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            selectOption();
        }
        
        // Quick restart
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            restartGame();
        }
        
        // Quick menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
        }
    }
    
    @Override
    public void render() {
        // Clear screen with dark red background
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(0.2f, 0.0f, 0.0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        begin2D();
        
        // Draw game over title
        drawCenteredText("LOJA MBAROI", 150);
        drawCenteredText("GAME OVER", 130);
        
        // Draw reason for game over
        drawCenteredText(gameOverReason, 100);
        
        // Draw stats
        drawCenteredText("Pikë: " + score, 70);
        drawCenteredText("Kohë e gjallë: " + String.format("%.1f", timeAlive) + "s", 50);
        
        // Draw game over options
        float startY = 10f;
        for (int i = 0; i < gameOverOptions.length; i++) {
            String option = gameOverOptions[i];
            
            // Add selection indicator
            if (i == selectedOption) {
                option = "> " + option + " <";
            }
            
            drawCenteredText(option, startY - (i * 30));
        }
        
        // Draw instructions
        drawCenteredText("W/S ose ↑/↓ për navigim", -60);
        drawCenteredText("ENTER për zgjedhje", -80);
        drawCenteredText("R për luajtje të shpejtë, ESC për menu", -100);
        
        end2D();
    }
    
    private void selectOption() {
        switch (selectedOption) {
            case 0: // Luaj Përsëri
                restartGame();
                break;
            case 1: // Menu Kryesore
                game.setScreen(new MenuScreen(game));
                break;
            case 2: // Dalje
                Gdx.app.exit();
                break;
        }
    }
    
    private void restartGame() {
        game.setScreen(new GameScreen(game));
    }
    
    @Override
    public void dispose() {
        super.dispose();
    }
}
