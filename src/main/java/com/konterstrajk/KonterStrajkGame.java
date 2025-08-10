package com.konterstrajk;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.konterstrajk.input.InputHandler;
import com.konterstrajk.screens.BaseScreen;
import com.konterstrajk.screens.MenuScreen;

/**
 * Klasa kryesore e lojës Konter Strajk
 * Main game class for Konter Strajk
 */
public class KonterStrajkGame extends ApplicationAdapter {
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private InputHandler inputHandler;
    
    // Screen management
    private BaseScreen currentScreen;
    private BaseScreen nextScreen;
    
    // 3D rendering
    private ModelBatch modelBatch;
    private Environment environment;
    private PerspectiveCamera camera;
    
    @Override
    public void create() {
        // Inicializimi i batch-it për renderim
        spriteBatch = new SpriteBatch();
        font = new BitmapFont();
        
        // Setup 3D rendering
        modelBatch = new ModelBatch();
        setupCamera();
        setupEnvironment();
        
        // Initialize game components
        inputHandler = new InputHandler();
        
        // Set input processor
        Gdx.input.setInputProcessor(inputHandler);
        
        // Fillo me menu screen
        setScreen(new MenuScreen(this));
        
        Gdx.app.log("KonterStrajk", "Loja është inicializuar me sukses!");
    }
    
    private void setupCamera() {
        camera = new PerspectiveCamera(75, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set(0f, 2f, 5f);
        camera.lookAt(0f, 0f, 0f);
        camera.near = 0.1f;
        camera.far = 300f;
        camera.update();
    }
    
    private void setupEnvironment() {
        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.4f, 0.4f, 0.4f, 1f));
        environment.add(new DirectionalLight().set(0.8f, 0.8f, 0.8f, -1f, -0.8f, -0.2f));
    }
    
    @Override
    public void render() {
        float deltaTime = Gdx.graphics.getDeltaTime();
        
        // Handle screen transitions
        if (nextScreen != null) {
            if (currentScreen != null) {
                currentScreen.hide();
            }
            currentScreen = nextScreen;
            currentScreen.show();
            nextScreen = null;
        }
        
        // Update and render current screen
        if (currentScreen != null) {
            currentScreen.update(deltaTime);
            currentScreen.render();
        }
    }
    
    /**
     * Ndërron në ekran të ri
     * Switch to a new screen
     */
    public void setScreen(BaseScreen screen) {
        this.nextScreen = screen;
    }
    
    @Override
    public void resize(int width, int height) {
        if (camera != null) {
            camera.viewportWidth = width;
            camera.viewportHeight = height;
            camera.update();
        }
        
        if (currentScreen != null) {
            currentScreen.resize(width, height);
        }
    }
    
    @Override
    public void pause() {
        if (currentScreen != null) {
            currentScreen.pause();
        }
    }
    
    @Override
    public void resume() {
        if (currentScreen != null) {
            currentScreen.resume();
        }
    }
    
    @Override
    public void dispose() {
        if (currentScreen != null) {
            currentScreen.dispose();
        }
        
        spriteBatch.dispose();
        font.dispose();
        modelBatch.dispose();
    }
    
    // Getters
    public PerspectiveCamera getCamera() { return camera; }
    public Environment getEnvironment() { return environment; }
    public SpriteBatch getSpriteBatch() { return spriteBatch; }
    public BitmapFont getFont() { return font; }
    public ModelBatch getModelBatch() { return modelBatch; }
}
