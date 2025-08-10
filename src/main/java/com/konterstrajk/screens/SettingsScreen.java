package com.konterstrajk.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.konterstrajk.KonterStrajkGame;

/**
 * Ekrani i cilësimeve të lojës
 * Game settings screen for configuration
 */
public class SettingsScreen extends BaseScreen {
    private enum SettingsCategory {
        GRAPHICS("Grafika"),
        AUDIO("Audio"),
        CONTROLS("Kontrollet"),
        GAMEPLAY("Loja");
        
        private final String displayName;
        
        SettingsCategory(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    private enum GraphicsSettings {
        RESOLUTION("Rezolucioni", new String[]{"800x600", "1024x768", "1280x720", "1920x1080"}),
        FULLSCREEN("Ekran i plotë", new String[]{"PO", "JO"}),
        VSYNC("V-Sync", new String[]{"PO", "JO"}),
        QUALITY("Cilësia", new String[]{"E ulët", "Mesatare", "E lartë"});
        
        private final String displayName;
        private final String[] options;
        private int currentIndex = 0;
        
        GraphicsSettings(String displayName, String[] options) {
            this.displayName = displayName;
            this.options = options;
        }
        
        public String getDisplayName() { return displayName; }
        public String[] getOptions() { return options; }
        public String getCurrentOption() { return options[currentIndex]; }
        public int getCurrentIndex() { return currentIndex; }
        public void nextOption() { currentIndex = (currentIndex + 1) % options.length; }
        public void previousOption() { currentIndex = (currentIndex - 1 + options.length) % options.length; }
    }
    
    private enum AudioSettings {
        MASTER_VOLUME("Volumi kryesor", 0, 100, 70),
        MUSIC_VOLUME("Muzika", 0, 100, 50),
        SFX_VOLUME("Efektet zanore", 0, 100, 80);
        
        private final String displayName;
        private final int min, max;
        private int currentValue;
        
        AudioSettings(String displayName, int min, int max, int defaultValue) {
            this.displayName = displayName;
            this.min = min;
            this.max = max;
            this.currentValue = defaultValue;
        }
        
        public String getDisplayName() { return displayName; }
        public int getCurrentValue() { return currentValue; }
        public void increase() { currentValue = Math.min(max, currentValue + 5); }
        public void decrease() { currentValue = Math.max(min, currentValue - 5); }
        public String getDisplayValue() { return currentValue + "%"; }
    }
    
    private SettingsCategory currentCategory = SettingsCategory.GRAPHICS;
    private int selectedItemIndex = 0;
    private boolean inCategorySelection = true;
    
    private String[] menuOptions = {"Zbato", "Rikthe", "Kthehu"}; // Apply, Reset, Back
    private int selectedMenuOption = 0;
    private boolean inMenuSelection = false;
    
    public SettingsScreen(KonterStrajkGame game) {
        super(game);
    }
    
    @Override
    public void show() {
        super.show();
        currentCategory = SettingsCategory.GRAPHICS;
        selectedItemIndex = 0;
        inCategorySelection = true;
        inMenuSelection = false;
        Gdx.input.setCursorCatched(false);
    }
    
    @Override
    public void update(float deltaTime) {
        handleInput();
    }
    
    private void handleInput() {
        // Navigation between modes
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) {
            if (inCategorySelection) {
                inCategorySelection = false;
                selectedItemIndex = 0;
            } else if (!inMenuSelection) {
                inMenuSelection = true;
                selectedMenuOption = 0;
            } else {
                inMenuSelection = false;
                inCategorySelection = true;
            }
        }
        
        // Back to menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
        }
        
        if (inCategorySelection) {
            handleCategoryNavigation();
        } else if (inMenuSelection) {
            handleMenuNavigation();
        } else {
            handleSettingsNavigation();
        }
    }
    
    private void handleCategoryNavigation() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            SettingsCategory[] categories = SettingsCategory.values();
            int currentIndex = currentCategory.ordinal();
            currentIndex = (currentIndex - 1 + categories.length) % categories.length;
            currentCategory = categories[currentIndex];
            selectedItemIndex = 0;
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            SettingsCategory[] categories = SettingsCategory.values();
            int currentIndex = currentCategory.ordinal();
            currentIndex = (currentIndex + 1) % categories.length;
            currentCategory = categories[currentIndex];
            selectedItemIndex = 0;
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            inCategorySelection = false;
        }
    }
    
    private void handleMenuNavigation() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            selectedMenuOption = (selectedMenuOption - 1 + menuOptions.length) % menuOptions.length;
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            selectedMenuOption = (selectedMenuOption + 1) % menuOptions.length;
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            executeMenuOption();
        }
    }
    
    private void handleSettingsNavigation() {
        int maxItems = getMaxItemsForCategory();
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            selectedItemIndex = (selectedItemIndex - 1 + maxItems) % maxItems;
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            selectedItemIndex = (selectedItemIndex + 1) % maxItems;
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            decreaseCurrentSetting();
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            increaseCurrentSetting();
        }
    }
    
    private int getMaxItemsForCategory() {
        switch (currentCategory) {
            case GRAPHICS: return GraphicsSettings.values().length;
            case AUDIO: return AudioSettings.values().length;
            case CONTROLS: return 3; // Placeholder
            case GAMEPLAY: return 2; // Placeholder
            default: return 1;
        }
    }
    
    private void increaseCurrentSetting() {
        switch (currentCategory) {
            case GRAPHICS:
                GraphicsSettings[] graphicsSettings = GraphicsSettings.values();
                if (selectedItemIndex < graphicsSettings.length) {
                    graphicsSettings[selectedItemIndex].nextOption();
                }
                break;
            case AUDIO:
                AudioSettings[] audioSettings = AudioSettings.values();
                if (selectedItemIndex < audioSettings.length) {
                    audioSettings[selectedItemIndex].increase();
                }
                break;
        }
    }
    
    private void decreaseCurrentSetting() {
        switch (currentCategory) {
            case GRAPHICS:
                GraphicsSettings[] graphicsSettings = GraphicsSettings.values();
                if (selectedItemIndex < graphicsSettings.length) {
                    graphicsSettings[selectedItemIndex].previousOption();
                }
                break;
            case AUDIO:
                AudioSettings[] audioSettings = AudioSettings.values();
                if (selectedItemIndex < audioSettings.length) {
                    audioSettings[selectedItemIndex].decrease();
                }
                break;
        }
    }
    
    private void executeMenuOption() {
        switch (selectedMenuOption) {
            case 0: // Zbato
                applySettings();
                break;
            case 1: // Rikthe
                resetSettings();
                break;
            case 2: // Kthehu
                game.setScreen(new MenuScreen(game));
                break;
        }
    }
    
    private void applySettings() {
        // TODO: Implement settings application
        Gdx.app.log("Settings", "Cilësimet u zbatuan!");
    }
    
    private void resetSettings() {
        // TODO: Implement settings reset
        Gdx.app.log("Settings", "Cilësimet u rikthyen në default!");
    }
    
    @Override
    public void render() {
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.3f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        begin2D();
        
        // Title
        drawCenteredText("CILËSIMET", 200);
        drawCenteredText("SETTINGS", 180);
        
        // Category tabs
        renderCategoryTabs();
        
        // Settings content
        renderSettingsContent();
        
        // Menu options
        renderMenuOptions();
        
        // Instructions
        renderInstructions();
        
        end2D();
    }
    
    private void renderCategoryTabs() {
        float startX = Gdx.graphics.getWidth() / 2f - 200;
        float y = 150;
        
        SettingsCategory[] categories = SettingsCategory.values();
        for (int i = 0; i < categories.length; i++) {
            String categoryName = categories[i].getDisplayName();
            
            if (inCategorySelection && categories[i] == currentCategory) {
                categoryName = "[" + categoryName + "]";
            } else if (categories[i] == currentCategory) {
                categoryName = ">" + categoryName + "<";
            }
            
            drawText(categoryName, startX + (i * 100), y);
        }
    }
    
    private void renderSettingsContent() {
        float startY = 120;
        
        switch (currentCategory) {
            case GRAPHICS:
                renderGraphicsSettings(startY);
                break;
            case AUDIO:
                renderAudioSettings(startY);
                break;
            case CONTROLS:
                renderControlsSettings(startY);
                break;
            case GAMEPLAY:
                renderGameplaySettings(startY);
                break;
        }
    }
    
    private void renderGraphicsSettings(float startY) {
        GraphicsSettings[] settings = GraphicsSettings.values();
        
        for (int i = 0; i < settings.length; i++) {
            String settingText = settings[i].getDisplayName() + ": " + settings[i].getCurrentOption();
            
            if (!inCategorySelection && !inMenuSelection && i == selectedItemIndex) {
                settingText = "> " + settingText + " <";
            }
            
            drawCenteredText(settingText, startY - (i * 25));
        }
    }
    
    private void renderAudioSettings(float startY) {
        AudioSettings[] settings = AudioSettings.values();
        
        for (int i = 0; i < settings.length; i++) {
            String settingText = settings[i].getDisplayName() + ": " + settings[i].getDisplayValue();
            
            if (!inCategorySelection && !inMenuSelection && i == selectedItemIndex) {
                settingText = "> " + settingText + " <";
            }
            
            drawCenteredText(settingText, startY - (i * 25));
        }
    }
    
    private void renderControlsSettings(float startY) {
        String[] controls = {"WASD: Lëvizje", "Mouse: Rotim", "Space: Kërcim"};
        
        for (int i = 0; i < controls.length; i++) {
            String controlText = controls[i];
            
            if (!inCategorySelection && !inMenuSelection && i == selectedItemIndex) {
                controlText = "> " + controlText + " <";
            }
            
            drawCenteredText(controlText, startY - (i * 25));
        }
    }
    
    private void renderGameplaySettings(float startY) {
        String[] gameplay = {"Vështirësia: Normale", "FOV: 90°"};
        
        for (int i = 0; i < gameplay.length; i++) {
            String gameplayText = gameplay[i];
            
            if (!inCategorySelection && !inMenuSelection && i == selectedItemIndex) {
                gameplayText = "> " + gameplayText + " <";
            }
            
            drawCenteredText(gameplayText, startY - (i * 25));
        }
    }
    
    private void renderMenuOptions() {
        float startY = -50;
        
        for (int i = 0; i < menuOptions.length; i++) {
            String option = menuOptions[i];
            
            if (inMenuSelection && i == selectedMenuOption) {
                option = "[" + option + "]";
            }
            
            drawText(option, 100 + (i * 120), startY);
        }
    }
    
    private void renderInstructions() {
        drawText("TAB: Ndryshon modalitetin", 10, 100);
        drawText("A/D ose ←/→: Navigon", 10, 80);
        drawText("W/S ose ↑/↓: Zgjedh cilësim", 10, 60);
        drawText("ENTER: Konfirmon", 10, 40);
        drawText("ESC: Kthehu në menu", 10, 20);
    }
    
    @Override
    public void dispose() {
        super.dispose();
    }
}
