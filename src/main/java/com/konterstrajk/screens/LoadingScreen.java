package com.konterstrajk.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.konterstrajk.KonterStrajkGame;

/**
 * Ekrani i ngarkimit për assets dhe burime
 * Loading screen for assets and resources
 */
public class LoadingScreen extends BaseScreen {
    private float loadingProgress = 0f;
    private float animationTime = 0f;
    private String currentLoadingText = "Ngarkon...";
    
    private String[] loadingTexts = {
        "Ngarkon hartat...",
        "Ngarkon armët...",
        "Ngarkon tingujt...",
        "Ngarkon teksturat...",
        "Përgatit botën...",
        "Gati për lojë!"
    };
    
    private int currentTextIndex = 0;
    private float textChangeTime = 0f;
    private final float TEXT_CHANGE_INTERVAL = 1.0f;
    
    private BaseScreen nextScreen;
    private boolean loadingComplete = false;
    
    public LoadingScreen(KonterStrajkGame game, BaseScreen nextScreen) {
        super(game);
        this.nextScreen = nextScreen;
    }
    
    @Override
    public void show() {
        super.show();
        loadingProgress = 0f;
        animationTime = 0f;
        currentTextIndex = 0;
        textChangeTime = 0f;
        loadingComplete = false;
        Gdx.input.setCursorCatched(false);
        
        // Start loading process
        startLoading();
    }
    
    private void startLoading() {
        // TODO: Implement actual asset loading here
        // For now, we'll simulate loading with progress updates
        Gdx.app.log("LoadingScreen", "Filloi ngarkimi i assets...");
    }
    
    @Override
    public void update(float deltaTime) {
        animationTime += deltaTime;
        textChangeTime += deltaTime;
        
        // Update loading progress (simulated)
        if (!loadingComplete) {
            loadingProgress += deltaTime * 0.3f; // Simulate loading speed
            
            if (loadingProgress >= 1.0f) {
                loadingProgress = 1.0f;
                loadingComplete = true;
                
                // Wait a bit before transitioning
                Gdx.app.postRunnable(() -> {
                    try {
                        Thread.sleep(500); // Short delay to show completion
                        if (nextScreen != null) {
                            game.setScreen(nextScreen);
                        } else {
                            game.setScreen(new MenuScreen(game));
                        }
                    } catch (InterruptedException e) {
                        Gdx.app.error("LoadingScreen", "Thread interrupted during loading completion");
                    }
                });
            }
        }
        
        // Update loading text
        if (textChangeTime >= TEXT_CHANGE_INTERVAL && !loadingComplete) {
            textChangeTime = 0f;
            currentTextIndex = (currentTextIndex + 1) % (loadingTexts.length - 1);
            currentLoadingText = loadingTexts[currentTextIndex];
        } else if (loadingComplete && currentTextIndex < loadingTexts.length - 1) {
            currentTextIndex = loadingTexts.length - 1;
            currentLoadingText = loadingTexts[currentTextIndex];
        }
    }
    
    @Override
    public void render() {
        // Clear screen with dark background
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        begin2D();
        
        // Game title
        drawCenteredText("KONTER STRAJK", 100);
        
        // Loading text
        drawCenteredText(currentLoadingText, 50);
        
        // Loading bar background
        float barWidth = 400f;
        float barHeight = 20f;
        float barX = (Gdx.graphics.getWidth() - barWidth) / 2f;
        float barY = Gdx.graphics.getHeight() / 2f - 50f;
        
        // Draw loading bar (simplified rectangle representation)
        renderLoadingBar(barX, barY, barWidth, barHeight);
        
        // Loading percentage
        int percentage = (int)(loadingProgress * 100);
        drawCenteredText(percentage + "%", 0);
        
        // Loading tips
        renderLoadingTips();
        
        // Animated dots
        renderAnimatedDots();
        
        end2D();
    }
    
    private void renderLoadingBar(float x, float y, float width, float height) {
        // Background bar (dark)
        // Note: This is a simplified representation
        // In a real implementation, you'd use ShapeRenderer or textures
        
        // Progress bar (filled portion)
        float progressWidth = width * loadingProgress;
        
        // Draw progress text representation
        String progressBar = "[";
        int totalBars = 30;
        int filledBars = (int)(totalBars * loadingProgress);
        
        for (int i = 0; i < totalBars; i++) {
            if (i < filledBars) {
                progressBar += "=";
            } else {
                progressBar += " ";
            }
        }
        progressBar += "]";
        
        // Center the progress bar
        float textWidth = progressBar.length() * 8; // Approximate character width
        float centeredX = (Gdx.graphics.getWidth() - textWidth) / 2f;
        drawText(progressBar, centeredX, y);
    }
    
    private void renderLoadingTips() {
        String[] tips = {
            "Këshillë: Përdor WASD për t'u lëvizur",
            "Këshillë: Përdor mouse për të shikuar rreth e qark",
            "Këshillë: Shtyp ESC për pause",
            "Këshillë: Shtyp R për të rikarkuar",
            "Këshillë: LMB për të qëlluar"
        };
        
        int tipIndex = (int)(animationTime * 0.5f) % tips.length;
        drawCenteredText(tips[tipIndex], -80);
    }
    
    private void renderAnimatedDots() {
        if (!loadingComplete) {
            int dotCount = (int)(animationTime * 2) % 4;
            String dots = "";
            for (int i = 0; i < dotCount; i++) {
                dots += ".";
            }
            
            drawText("Ngarkon" + dots, Gdx.graphics.getWidth() / 2f + 100, Gdx.graphics.getHeight() / 2f + 50);
        }
    }
    
    @Override
    public void hide() {
        super.hide();
    }
    
    @Override
    public void dispose() {
        super.dispose();
        // Clean up any loading resources if needed
    }
    
    // Utility methods for actual asset loading (to be implemented)
    
    /**
     * Load texture assets
     */
    private void loadTextures() {
        // TODO: Implement texture loading
        Gdx.app.log("LoadingScreen", "Loading textures...");
    }
    
    /**
     * Load audio assets
     */
    private void loadAudio() {
        // TODO: Implement audio loading
        Gdx.app.log("LoadingScreen", "Loading audio...");
    }
    
    /**
     * Load 3D models
     */
    private void loadModels() {
        // TODO: Implement model loading
        Gdx.app.log("LoadingScreen", "Loading 3D models...");
    }
    
    /**
     * Load maps/levels
     */
    private void loadMaps() {
        // TODO: Implement map loading
        Gdx.app.log("LoadingScreen", "Loading maps...");
    }
    
    // Getters
    public float getLoadingProgress() {
        return loadingProgress;
    }
    
    public boolean isLoadingComplete() {
        return loadingComplete;
    }
}
