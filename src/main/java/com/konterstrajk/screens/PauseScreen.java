package com.konterstrajk.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.konterstrajk.KonterStrajkGame;

/**
 * Ekrani i pauzës së lojës
 * Game pause screen with resume/exit options
 */
public class PauseScreen extends BaseScreen {
    private GameScreen gameScreen;
    private String[] pauseOptions = {


























        
        "Vazhdo",
        "Menuja",
        "Dalje"       
    };
    
    private int selectedOption = 0;
    private float animationTime = 0f;
    
    public PauseScreen(KonterStrajkGame game, GameScreen gameScreen) {
        super(game);
        this.gameScreen = gameScreen;
    }
    
    @Override
    public void show() {
        super.show();
        selectedOption = 0;
        animationTime = 0f;
        Gdx.input.setCursorCatched(false);
    }
    
    @Override
    public void update(float deltaTime) {
        animationTime += deltaTime;
        
        // Handle pause menu navigation
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            selectedOption--;
            if (selectedOption < 0) {
                selectedOption = pauseOptions.length - 1;
            }
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            selectedOption++;
            if (selectedOption >= pauseOptions.length) {
                selectedOption = 0;
            }
        }
        
        // Handle menu selection
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            selectOption();
        }
        
        // Quick resume
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            resumeGame();
        }
    }
    
    @Override
    public void render() {
        // Clear screen with semi-transparent dark overlay
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(0.0f, 0.0f, 0.0f, 0.7f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        begin2D();
        
        // Draw pause title
        drawCenteredText("LOJA ËSHTË NDALUR", 100);
        drawCenteredText("GAME PAUSED", 80);
        
        // Draw pause options
        float startY = 30f;
        for (int i = 0; i < pauseOptions.length; i++) {
            String option = pauseOptions[i];
            
            // Add selection indicator
            if (i == selectedOption) {
                // Visual indication of selection
                option = "> " + option + " <";
            }
            
            drawCenteredText(option, startY - (i * 30));
        }
        
        // Draw instructions
        drawCenteredText("W/S ose ↑/↓ për navigim", -60);
        drawCenteredText("ENTER për zgjedhje, ESC për vazhdim", -90);
        
        // Game stats if available
        if (gameScreen != null && gameScreen.getPlayer() != null) {
            drawText("Shëndet: " + (int)gameScreen.getPlayer().getHealth(), 10, 80);
            drawText("Plumba: " + gameScreen.getPlayer().getAmmo() + "/" + 
                    gameScreen.getPlayer().getTotalAmmo(), 10, 60);
        }
        
        end2D();
    }
    
    private void selectOption() {
        switch (selectedOption) {
            case 0: // Vazhdo
                resumeGame();
                break;
            case 1: // Menu
                game.setScreen(new MenuScreen(game));
                break;
            case 2: // Dalje
                Gdx.app.exit();
                break;
        }
    }
    
    private void resumeGame() {
        if (gameScreen != null) {
            game.setScreen(gameScreen);
        }
    }
    
    @Override
    public void dispose() {
        super.dispose();
        // Don't dispose gameScreen here - it might be resumed
    }
}
