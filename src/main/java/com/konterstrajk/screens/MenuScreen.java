package com.konterstrajk.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.konterstrajk.KonterStrajkGame;

/**
 * Ekrani i menusë kryesore
 * Main menu screen with navigation options
 */
public class MenuScreen extends BaseScreen {
    private String[] menuOptions = {





































        
        "Fillo Lojën", // Start Game
        "Cilësimet",   // Settings
        "Dalje"        // Exit
    };
    
    private int selectedOption = 0;
    private float animationTime = 0f;
    
    public MenuScreen(KonterStrajkGame game) {
        super(game);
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
        
        // Handle menu navigation
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            selectedOption--;
            if (selectedOption < 0) {
                selectedOption = menuOptions.length - 1;
            }
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            selectedOption++;
            if (selectedOption >= menuOptions.length) {
                selectedOption = 0;
            }
        }
        
        // Handle menu selection
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            selectOption();
        }
        
        // Quick start with specific keys
        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            game.setScreen(new GameScreen(game));
        }
        
        // Exit game
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }
    
    @Override
    public void render() {
        // Clear screen with dark background
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        begin2D();
        
        // Draw title
        drawCenteredText("KONTER STRAJK", 150);
        drawCenteredText("Counter-Strike në Shqip", 120);
        
        // Draw menu options
        float startY = 50f;
        for (int i = 0; i < menuOptions.length; i++) {
            String option = menuOptions[i];
            
            // Add selection indicator
            if (i == selectedOption) {
                // Visual pulsing effect for selected option
                option = "> " + option + " <";
                // You could add color effects here with a colored font
            }
            
            drawCenteredText(option, startY - (i * 30));
        }
        
        // Draw instructions
        drawCenteredText("Përdor W/S ose ↑/↓ për të naviguar", -80);
        drawCenteredText("ENTER për të zgjedhur, ESC për të dalë", -110);
        drawCenteredText("F1 për fillim të shpejtë", -140);
        
        // Draw version info
        drawText("v0.1.0 Alpha", 10, 30);
        drawText("LibGDX Engine", 10, 10);
        
        end2D();
    }
    
    private void selectOption() {
        switch (selectedOption) {
            case 0: // Fillo Lojën
                game.setScreen(new GameScreen(game));
                break;
            case 1: // Cilësimet
                // TODO: Implement settings screen
                Gdx.app.log("Menu", "Cilësimet - së shpejti!");
                break;
            case 2: // Dalje
                Gdx.app.exit();
                break;
        }
    }
    
    @Override
    public void dispose() {
        super.dispose();
    }
}
