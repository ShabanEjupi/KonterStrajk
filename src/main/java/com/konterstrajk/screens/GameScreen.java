package com.konterstrajk.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.konterstrajk.KonterStrajkGame;
import com.konterstrajk.entities.Player;
import com.konterstrajk.entities.Enemy;
import com.konterstrajk.world.GameWorld;

/**
 * Ekrani i lojës kryesore
 * Main game screen where gameplay takes place
 */
public class GameScreen extends BaseScreen {
    private Player player;
    private GameWorld gameWorld;
    private boolean gameStarted = false;
    
    public GameScreen(KonterStrajkGame game) {
        super(game);
    }
    
    @Override
    public void show() {
        super.show();
        initializeGame();
        Gdx.input.setCursorCatched(true);
    }
    
    private void initializeGame() {
        // Krijo botën e lojës
        // Create game world
        gameWorld = new GameWorld();
        
        // Krijo lojtarin në pozicionin fillestar - larg objekteve
        // Create player at starting position - away from objects
        player = new Player(new Vector3(-2, 1, -2)); // Pozicion më i sigurt
        
        // Lidhja e player me game world për collision detection
        // Connect player to game world for collision detection
        player.setGameWorld(gameWorld);
        
        gameStarted = true;
        
        // Enable depth testing for 3D
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        
        Gdx.app.log("GameScreen", "Loja u inicializua - lojtari dhe bota u krijuan");
    }
    
    @Override
    public void update(float deltaTime) {
        handleInput();
        
        if (gameStarted && player != null) {
            player.update(deltaTime);
            
            // Azhurno botën e lojës (enemies, etc.)
            // Update game world (enemies, etc.)
            if (gameWorld != null) {
                gameWorld.update(deltaTime, player);
            }
            
            // Azhurno kamerën sipas pozicionit të lojtarit
            // Update camera based on player position
            camera.position.set(player.getPosition());
            camera.position.y += 1.6f; // Eye height
            camera.direction.set(player.getDirection());
            camera.update();
        }
    }
    
    private void handleInput() {
        // ESC për të shkuar në pause ose menu
        // ESC to go to pause or menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new PauseScreen(game, this));
        }
        
        // F1 për të kthyer në menu
        // F1 to return to menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            game.setScreen(new MenuScreen(game));
        }
        
        // B për të hapur dyqanin e armëve
        // B to open weapon shop
        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            game.setScreen(new WeaponShopScreen(game, player, this));
        }
        
        // Tab për të treguar informacionet e lojës
        // Tab to show game info
        if (Gdx.input.isKeyPressed(Input.Keys.TAB)) {
            // Show detailed game info
        }
    }
    
    @Override
    public void render() {
        // Pastro ekranin
        // Clear screen
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(0.5f, 0.8f, 1.0f, 1f); // Sky blue
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        
        // Renderim 3D
        // 3D rendering
        render3D();
        
        // Renderim UI
        // UI rendering
        renderUI();
    }
    
    private void render3D() {
        begin3D();
        
        // Render world first
        if (gameWorld != null) {
            gameWorld.render(modelBatch, environment);
        }
        
        // Then render player (weapon)
        if (player != null) {
            player.render(modelBatch, environment);
        }
        
        // Këtu do të renderohen objekte të tjera 3D në të ardhmen
        // Here other 3D objects will be rendered in the future
        
        end3D();
    }
    
    private void renderUI() {
        begin2D();
        
        // Crosshair - shënjestër në qendër
        // Crosshair in center
        drawCenteredText("+", 0);
        
        if (player != null) {
            // HUD Elements - më të organizuara
            // HUD Elements - better organized
            drawText("╔══════════════════════════════════════╗", 10, Gdx.graphics.getHeight() - 10);
            
            // Health dengan color coding
            float health = player.getHealth();
            if (health > 70) {
                font.setColor(Color.GREEN);
            } else if (health > 30) {
                font.setColor(Color.YELLOW);
            } else {
                font.setColor(Color.RED);
            }
            drawText("║ SHËNDET: " + String.format("%3.0f", health) + "/100 HP            ║", 10, Gdx.graphics.getHeight() - 30);
            font.setColor(Color.WHITE);
            
            // Ammo dengan color coding
            int ammo = player.getAmmo();
            int totalAmmo = player.getTotalAmmo();
            if (ammo == 0) {
                font.setColor(Color.RED);
            } else if (ammo < 5) {
                font.setColor(Color.YELLOW);
            } else {
                font.setColor(Color.CYAN);
            }
            drawText("║ PLUMBA:  " + String.format("%2d", ammo) + "/" + String.format("%2d", totalAmmo) + "               ║", 10, Gdx.graphics.getHeight() - 50);
            font.setColor(Color.WHITE);
            
            // Money dengan highlight warna emas
            font.setColor(Color.GOLD);
            drawText("║ PARA:    $" + String.format("%4d", player.getMoney()) + "                  ║", 10, Gdx.graphics.getHeight() - 70);
            font.setColor(Color.WHITE);
            
            // Weapon info
            if (player.getCurrentWeapon() != null) {
                String weaponName = player.getCurrentWeapon().getWeaponName();
                font.setColor(Color.LIME);
                drawText("║ ARMA:    " + String.format("%-15s", weaponName) + "     ║", 10, Gdx.graphics.getHeight() - 90);
                font.setColor(Color.ORANGE);
                drawText("║ DËMTIMI: " + String.format("%.0f", player.getCurrentWeapon().getDamage()) + " DMG                 ║", 10, Gdx.graphics.getHeight() - 110);
                font.setColor(Color.WHITE);
            } else {
                font.setColor(Color.RED);
                drawText("║ ARMA:    Pa armë                     ║", 10, Gdx.graphics.getHeight() - 90);
                font.setColor(Color.WHITE);
            }
            drawText("╚══════════════════════════════════════╝", 10, Gdx.graphics.getHeight() - 130);
            
            // Enemy information - shtoj informacion për armiqtë
            if (gameWorld != null && gameWorld.getEnemies().size > 0) {
                drawText("╔═══════════════════════════════════════╗", 10, Gdx.graphics.getHeight() - 160);
                drawText("║ ARMIQ: " + gameWorld.getEnemies().size + " aktivë                    ║", 10, Gdx.graphics.getHeight() - 180);
                
                // Shfaq armikun më të afërt
                Enemy closestEnemy = null;
                float closestDistance = Float.MAX_VALUE;
                for (Enemy enemy : gameWorld.getEnemies()) {
                    if (!enemy.isDead()) {
                        float distance = enemy.getPosition().dst(player.getPosition());
                        if (distance < closestDistance) {
                            closestDistance = distance;
                            closestEnemy = enemy;
                        }
                    }
                }
                
                if (closestEnemy != null) {
                    font.setColor(closestDistance < 10 ? Color.RED : Color.YELLOW);
                    drawText("║ MË I AFËRTI: " + String.format("%.1fm", closestDistance) + "               ║", 10, Gdx.graphics.getHeight() - 200);
                    font.setColor(Color.WHITE);
                }
                drawText("╚═══════════════════════════════════════╝", 10, Gdx.graphics.getHeight() - 220);
            }
            
            // Player status - me ngjyra
            String status = "";
            if (player.isSprinting()) {
                font.setColor(Color.RED);
                status += "VRAPO ";
            } else if (player.isMoving()) {
                font.setColor(Color.ORANGE);
                status += "LËVIZ ";
            } else {
                font.setColor(Color.GREEN);
                status += "QËNDRO ";
            }
            if (player.getCurrentWeapon() != null && player.getCurrentWeapon().isFiring()) {
                font.setColor(Color.YELLOW);
                status += "QËLLON ";
            }
            if (!status.isEmpty()) {
                drawText("STATUS: " + status, 10, Gdx.graphics.getHeight() - 150);
                font.setColor(Color.WHITE); // Reset color
            }
        }
        
        // Game instructions - më të organizuara
        drawText("╔═══════════════════════════════════════════════════════════════════════════╗", 10, 110);
        drawText("║ KONTROLLET:                                                               ║", 10, 90);
        drawText("║ ESC - Pause │ F1 - Menu │ B - Dyqan │ WASD - Lëviz │ Mouse - Shiko    ║", 10, 70);
        drawText("║ LMB - Qëllim │ R - Rikarko │ Shift - Vrapo │ TAB - Info │ F - Çliro   ║", 10, 50);
        drawText("╚═══════════════════════════════════════════════════════════════════════════╝", 10, 30);
        
        // Debug info (optional)
        if (Gdx.input.isKeyPressed(Input.Keys.F3)) {
            drawText("FPS: " + Gdx.graphics.getFramesPerSecond(), 
                    Gdx.graphics.getWidth() - 100, Gdx.graphics.getHeight() - 20);
            if (player != null) {
                Vector3 pos = player.getPosition();
                drawText(String.format("Pos: %.1f, %.1f, %.1f", pos.x, pos.y, pos.z), 
                        Gdx.graphics.getWidth() - 200, Gdx.graphics.getHeight() - 50);
            }
        }
        
        end2D();
    }
    
    @Override
    public void hide() {
        super.hide();
        Gdx.input.setCursorCatched(false);
    }
    
    @Override
    public void dispose() {
        super.dispose();
        if (player != null) {
            player.dispose();
        }
        if (gameWorld != null) {
            gameWorld.dispose();
        }
    }
    
    // Getters for pause screen
    public Player getPlayer() { return player; }
    public boolean isGameStarted() { return gameStarted; }
}
