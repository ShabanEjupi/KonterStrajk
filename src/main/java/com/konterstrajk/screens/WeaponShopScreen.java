package com.konterstrajk.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.konterstrajk.KonterStrajkGame;
import com.konterstrajk.entities.Player;
import com.konterstrajk.entities.Weapon;

/**
 * Ekrani i dyqanit të armëve - Weapon shop screen
 * Ku lojtari mund të blejë armë të ndryshme
 */
public class WeaponShopScreen extends BaseScreen {
    private Player player;
    private GameScreen gameScreen;
    private int selectedWeapon = 0;
    private String lastTransactionMessage = "";
    private float transactionMessageTime = 0f;
    
    // Weapon prices
    private final int AK47_PRICE = 2700;
    private final int M4A1_PRICE = 3100;
    private final int PISTOL_PRICE = 500;
    
    private final String[] weaponNames = {"AK-47", "M4A1", "Pistol"};
    private final int[] weaponPrices = {AK47_PRICE, M4A1_PRICE, PISTOL_PRICE};
    private final String[] weaponDescriptions = {
        "Pushkë e fuqishme me dëmtim të lartë (35 DMG)",
        "Pushkë më e saktë me rreze më të gjatë (30 DMG)", 
        "Pistoletë e shpejtë dhe e lirë (25 DMG)"
    };
    private final String[] weaponStats = {
        "Dëmtimi: 35 | Plumba: 30 | Rreza: 150m",
        "Dëmtimi: 30 | Plumba: 30 | Rreza: 200m",
        "Dëmtimi: 25 | Plumba: 12 | Rreza: 50m"
    };
    
    public WeaponShopScreen(KonterStrajkGame game, Player player, GameScreen gameScreen) {
        super(game);
        this.player = player;
        this.gameScreen = gameScreen;
    }
    
    @Override
    public void show() {
        super.show();
        Gdx.input.setCursorCatched(false);
    }
    
    @Override
    public void update(float deltaTime) {
        handleInput();
        
        // Update transaction message timer
        if (transactionMessageTime > 0) {
            transactionMessageTime -= deltaTime;
            if (transactionMessageTime <= 0) {
                lastTransactionMessage = "";
            }
        }
    }
    
    private void handleInput() {
        // Navigation
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            selectedWeapon = Math.max(0, selectedWeapon - 1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            selectedWeapon = Math.min(weaponNames.length - 1, selectedWeapon + 1);
        }
        
        // Buy weapon
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            buySelectedWeapon();
        }
        
        // Back to game
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            game.setScreen(gameScreen);
        }
    }
    
    private void buySelectedWeapon() {
        int price = weaponPrices[selectedWeapon];
        String weaponName = weaponNames[selectedWeapon];
        
        // Check if player already has this weapon
        if (player.getCurrentWeapon() != null && 
            player.getCurrentWeapon().getWeaponName().equals(weaponName)) {
            lastTransactionMessage = "⚠ Keni tashmë " + weaponName + "!";
            transactionMessageTime = 3f;
            Gdx.app.log("WeaponShop", "Lojtari ka tashmë " + weaponName);
            return;
        }
        
        if (player.getMoney() >= price) {
            if (player.spendMoney(price)) {
                
                // Give weapon to player
                Weapon newWeapon;
                switch (selectedWeapon) {
                    case 0:
                        newWeapon = Weapon.createAK47();
                        break;
                    case 1:
                        newWeapon = Weapon.createM4A1();
                        break;
                    case 2:
                        newWeapon = Weapon.createPistol();
                        break;
                    default:
                        newWeapon = Weapon.createPistol();
                        break;
                }
                
                // Set new weapon to player
                player.setCurrentWeapon(newWeapon);
                
                lastTransactionMessage = "✓ Bleni " + weaponName + " për $" + price + "! Vendoset automatikisht.";
                transactionMessageTime = 4f; // Show message for 4 seconds
                
                Gdx.app.log("WeaponShop", "Bleve " + weaponName + " për $" + price);
                Gdx.app.log("WeaponShop", "Para të mbetura: $" + player.getMoney());
            }
            
        } else {
            int needed = price - player.getMoney();
            lastTransactionMessage = "✗ Ju nevojiten $" + needed + " më për " + weaponName + "!";
            transactionMessageTime = 3f;
            Gdx.app.log("WeaponShop", "Nuk ke mjaftueshëm para për " + weaponName + " (nevojiten $" + needed + " më)");
        }
    }
    
    @Override
    public void render() {
        // Clear screen
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        begin2D();
        
        // Title
        drawCenteredText("=== DYQANI I ARMËVE / WEAPON SHOP ===", 120);
        drawCenteredText("Para tuaja / Your money: $" + player.getMoney(), 70);
        
        // Current weapon info
        if (player.getCurrentWeapon() != null) {
            drawCenteredText("Arma aktuale: " + player.getCurrentWeapon().getWeaponName(), 40);
        } else {
            drawCenteredText("Nuk keni armë të zgjedhur", 40);
        }
        
        // Weapon list
        float startY = Gdx.graphics.getHeight() - 220;
        for (int i = 0; i < weaponNames.length; i++) {
            Color color = (i == selectedWeapon) ? Color.YELLOW : Color.WHITE;
            font.setColor(color);
            
            String weaponInfo = (i + 1) + ". " + weaponNames[i] + " - $" + weaponPrices[i];
            drawText(weaponInfo, 50, startY - i * 100);
            
            // Description
            font.setColor(Color.LIGHT_GRAY);
            drawText("   " + weaponDescriptions[i], 50, startY - i * 100 - 20);
            
            // Stats
            font.setColor(Color.CYAN);
            drawText("   " + weaponStats[i], 50, startY - i * 100 - 40);
            
            // Affordability
            if (player.getMoney() >= weaponPrices[i]) {
                font.setColor(Color.GREEN);
                drawText("   ✓ Mund ta blini / Can afford", 50, startY - i * 100 - 60);
            } else {
                font.setColor(Color.RED);
                drawText("   ✗ Nuk keni mjaftueshëm para / Can't afford", 50, startY - i * 100 - 60);
            }
        }
        
        // Instructions
        font.setColor(Color.WHITE);
        drawText("╔══════════════════════════════════════════════════════════╗", 30, 180);
        drawText("║ KONTROLLET / CONTROLS:                                   ║", 30, 160);
        drawText("║ W/S ose UP/DOWN - Zgjidh armën / Select weapon           ║", 30, 140);
        drawText("║ ENTER ose SPACE - Blej armën / Buy weapon                ║", 30, 120);
        drawText("║ ESC ose B - Kthehu në lojë / Back to game               ║", 30, 100);
        drawText("╚══════════════════════════════════════════════════════════╝", 30, 80);
        
        // Selected weapon highlight
        font.setColor(Color.YELLOW);
        drawText(">>> ZGJEDHUR: " + weaponNames[selectedWeapon] + " <<<", 50, 50);
        
        // Transaction message
        if (!lastTransactionMessage.isEmpty()) {
            if (lastTransactionMessage.startsWith("✓")) {
                font.setColor(Color.GREEN);
            } else {
                font.setColor(Color.RED);
            }
            drawCenteredText(lastTransactionMessage, -50);
        }
        
        end2D();
    }
    
    @Override
    public void hide() {
        super.hide();
    }
}
