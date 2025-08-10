package com.konterstrajk.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.konterstrajk.KonterStrajkGame;

/**
 * Klasa bazë për të gjitha ekranet e lojës
 * Base class for all game screens providing common functionality
 */
public abstract class BaseScreen {
    protected KonterStrajkGame game;
    protected SpriteBatch spriteBatch;
    protected BitmapFont font;
    protected ModelBatch modelBatch;
    protected Environment environment;
    protected PerspectiveCamera camera;
    
    // Screen state
    protected boolean isActive = false;
    protected boolean isPaused = false;
    
    public BaseScreen(KonterStrajkGame game) {
        this.game = game;
        this.spriteBatch = game.getSpriteBatch();
        this.font = game.getFont();
        this.modelBatch = game.getModelBatch();
        this.environment = game.getEnvironment();
        this.camera = game.getCamera();
    }
    
    /**
     * E thirret kur ekrani aktivizohet
     * Called when screen becomes active
     */
    public void show() {
        this.isActive = true;
        this.isPaused = false;
        Gdx.app.log("Screen", getClass().getSimpleName() + " u aktivizua");
    }
    
    /**
     * E thirret çdo frame për të azhurnuar logjikën e ekranit
     * Called every frame to update screen logic
     */
    public abstract void update(float deltaTime);
    
    /**
     * E thirret çdo frame për të vizatuar ekranin
     * Called every frame to render the screen
     */
    public abstract void render();
    
    /**
     * E thirret kur dritarja ndryshon madhësinë
     * Called when window is resized
     */
    public void resize(int width, int height) {
        if (camera != null) {
            camera.viewportWidth = width;
            camera.viewportHeight = height;
            camera.update();
        }
    }
    
    /**
     * E thirret kur ekrani hidhet ose ndryshon
     * Called when screen is hidden or changed
     */
    public void hide() {
        this.isActive = false;
        Gdx.app.log("Screen", getClass().getSimpleName() + " u fsheh");
    }
    
    /**
     * E thirret për të pastruar resurset
     * Called to dispose of resources
     */
    public void dispose() {
        // Override në subclasses nëse nevojitet
        // Override in subclasses if needed
    }
    
    /**
     * E thirret kur aplikacioni ndalet përkohësisht
     * Called when application is paused
     */
    public void pause() {
        this.isPaused = true;
    }
    
    /**
     * E thirret kur aplikacioni rifillon
     * Called when application resumes
     */
    public void resume() {
        this.isPaused = false;
    }
    
    // Utility methods për renderim
    // Utility methods for rendering
    
    /**
     * Fillo renderimin 2D
     * Begin 2D rendering
     */
    protected void begin2D() {
        spriteBatch.begin();
    }
    
    /**
     * Mbaro renderimin 2D
     * End 2D rendering
     */
    protected void end2D() {
        spriteBatch.end();
    }
    
    /**
     * Fillo renderimin 3D
     * Begin 3D rendering
     */
    protected void begin3D() {
        modelBatch.begin(camera);
    }
    
    /**
     * Mbaro renderimin 3D
     * End 3D rendering
     */
    protected void end3D() {
        modelBatch.end();
    }
    
    /**
     * Vizato tekst në qendër të ekranit
     * Draw centered text on screen
     */
    protected void drawCenteredText(String text, float yOffset) {
        // LibGDX uses GlyphLayout for text measurements in newer versions
        float textWidth = text.length() * 10; // Approximate width for now
        float x = (Gdx.graphics.getWidth() - textWidth) / 2;
        float y = Gdx.graphics.getHeight() / 2 + yOffset;
        font.draw(spriteBatch, text, x, y);
    }
    
    /**
     * Vizato tekst në pozicion të specifikuar
     * Draw text at specified position
     */
    protected void drawText(String text, float x, float y) {
        font.draw(spriteBatch, text, x, y);
    }
    
    // Getters
    public boolean isActive() { return isActive; }
    public boolean isPaused() { return isPaused; }
    public KonterStrajkGame getGame() { return game; }
}
