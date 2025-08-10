package com.konterstrajk.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.math.Vector3;
import com.konterstrajk.world.GameWorld;

/**
 * Klasa e lojtarit - Player class
 * Përmban logjikën për lëvizjen, orientimin dhe veprimet e lojtarit
 */
public class Player {
    private Vector3 position;
    private Vector3 direction;
    private Vector3 velocity;
    private GameWorld gameWorld; // Reference për collision detection
    
    // Karakteristikat e lojtarit
    private float speed = 5f;
    private float mouseSensitivity = 0.5f;
    private float health = 100f;
    private int ammo = 30;
    private int totalAmmo = 90;
    private float playerRadius = 0.3f; // Radiusi i lojtarit për kolizionet
    private int money = 3500; // Sistema e parave - më shumë para për testim
    
    // Weapon system
    private Weapon currentWeapon;
    
    // 3D Model
    private Model playerModel;
    private ModelInstance modelInstance;
    
    // Movement flags
    private boolean isMoving = false;
    private boolean isSprinting = false;
    
    public Player(Vector3 startPosition) {
        this.position = new Vector3(startPosition);
        this.direction = new Vector3(0, 0, -1);
        this.velocity = new Vector3();
        
        // Initialize weapon
        this.currentWeapon = Weapon.createAK47();
        this.ammo = currentWeapon.getCurrentAmmo();
        this.totalAmmo = 90;
        
        createPlayerModel();
    }
    
    // Setter për game world (do të vendoset nga GameScreen)
    public void setGameWorld(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
    }
    
    private void createPlayerModel() {
        ModelBuilder modelBuilder = new ModelBuilder();
        // Krijo një model të thjeshtë për lojtarin (një kub për tani)
        playerModel = modelBuilder.createBox(0.5f, 1.8f, 0.5f,
                new Material(ColorAttribute.createDiffuse(0.2f, 0.6f, 1f, 1f)),
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        
        modelInstance = new ModelInstance(playerModel);
        updateModelTransform();
    }
    
    public void update(float deltaTime) {
        handleMovement(deltaTime);
        handleMouseLook();
        
        // Update weapon
        if (currentWeapon != null) {
            currentWeapon.update(deltaTime, position, direction);
        }
        
        updateModelTransform();
    }
    
    private void handleMovement(float deltaTime) {
        velocity.set(0, 0, 0);
        isMoving = false;
        
        // Sprint check
        isSprinting = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT);
        float currentSpeed = isSprinting ? speed * 1.5f : speed;
        
        // Movement input
        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            velocity.add(direction.x, 0, direction.z);
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            velocity.sub(direction.x, 0, direction.z);
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            // Strafe left
            Vector3 right = new Vector3(direction).crs(Vector3.Y);
            velocity.sub(right.x, 0, right.z);
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            // Strafe right
            Vector3 right = new Vector3(direction).crs(Vector3.Y);
            velocity.add(right.x, 0, right.z);
            isMoving = true;
        }
        
        // Normalize and apply speed
        if (velocity.len() > 0) {
            velocity.nor().scl(currentSpeed * deltaTime);
            
            // Kontrollo kolizionet para se të lëvizësh
            // Check collisions before moving
            Vector3 newPosition = new Vector3(position).add(velocity);
            
            if (gameWorld == null || gameWorld.isPositionValid(newPosition, playerRadius)) {
                position.set(newPosition);
            } else {
                // Provo lëvizje në akset individuale
                // Try movement on individual axes
                Vector3 xMovement = new Vector3(position.x + velocity.x, position.y, position.z);
                Vector3 zMovement = new Vector3(position.x, position.y, position.z + velocity.z);
                
                if (gameWorld.isPositionValid(xMovement, playerRadius)) {
                    position.x = xMovement.x;
                }
                if (gameWorld.isPositionValid(zMovement, playerRadius)) {
                    position.z = zMovement.z;
                }
            }
        }
        
        // Shooting
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && currentWeapon != null) {
            if (currentWeapon.fire()) {
                ammo = currentWeapon.getCurrentAmmo();
                Gdx.app.log("Player", "Qëllim me " + currentWeapon.getWeaponName() + "! Plumba: " + ammo);
            }
        }
        
        // Reload
        if (Gdx.input.isKeyJustPressed(Input.Keys.R) && currentWeapon != null) {
            reload();
        }
    }
    
    private void handleMouseLook() {
        if (Gdx.input.isCursorCatched()) {
            float deltaX = -Gdx.input.getDeltaX() * mouseSensitivity;
            // float deltaY = -Gdx.input.getDeltaY() * mouseSensitivity; // For future vertical look
            
            // Horizontal rotation (Y-axis)
            direction.rotate(Vector3.Y, deltaX);
            
            // Vertical rotation would need camera pitch implementation
            // For now, we keep it simple with just horizontal look
        }
    }
    
    private void reload() {
        if (currentWeapon != null && totalAmmo > 0) {
            int bulletsNeeded = currentWeapon.getMaxAmmo() - currentWeapon.getCurrentAmmo();
            int bulletsToReload = Math.min(bulletsNeeded, totalAmmo);
            
            currentWeapon.reload();
            ammo = currentWeapon.getCurrentAmmo();
            totalAmmo -= bulletsToReload;
            
            // Shtoj pak para për rikarkim (simulon gjuetjen e municionit)
            // Add some money for reloading (simulates scavenging ammunition)
            if (bulletsToReload > 0) {
                addMoney(15); // Rritur nga 10 në 15 për më shumë para
                Gdx.app.log("Player", "Rikarkim " + currentWeapon.getWeaponName() + "! Plumba: " + ammo + "/" + totalAmmo + " (+$15)");
            } else {
                Gdx.app.log("Player", "Rikarkim " + currentWeapon.getWeaponName() + "! Plumba: " + ammo + "/" + totalAmmo);
            }
        }
    }
    
    private void updateModelTransform() {
        modelInstance.transform.setToTranslation(position);
    }
    
    public void render(ModelBatch modelBatch, Environment environment) {
        // Note: In FPS games, usually we don't render the player model from first person view
        // modelBatch.render(modelInstance, environment);
        
        // Render weapon
        if (currentWeapon != null) {
            currentWeapon.render(modelBatch, environment);
        }
    }
    
    public void takeDamage(float damage) {
        health -= damage;
        if (health <= 0) {
            health = 0;
            // Handle player death
            Gdx.app.log("Player", "Lojtari vdiq!");
        }
    }
    
    public void dispose() {
        if (playerModel != null) {
            playerModel.dispose();
        }
        if (currentWeapon != null) {
            currentWeapon.dispose();
        }
    }
    
    // Getters and setters
    public Vector3 getPosition() { return position; }
    public Vector3 getDirection() { return direction; }
    public float getHealth() { return health; }
    public int getAmmo() { return ammo; }
    public int getTotalAmmo() { return totalAmmo; }
    public boolean isMoving() { return isMoving; }
    public boolean isSprinting() { return isSprinting; }
    public Weapon getCurrentWeapon() { return currentWeapon; }
    
    // Money system
    public int getMoney() { return money; }
    public boolean spendMoney(int amount) {
        if (money >= amount) {
            money -= amount;
            return true;
        }
        return false;
    }
    public void addMoney(int amount) { money += amount; }
    
    public void setPosition(Vector3 position) {
        this.position.set(position);
    }
    
    public void setHealth(float health) {
        this.health = Math.max(0, Math.min(100, health));
    }
    
    public void setCurrentWeapon(Weapon weapon) {
        if (this.currentWeapon != null) {
            this.currentWeapon.dispose();
        }
        this.currentWeapon = weapon;
        if (weapon != null) {
            this.ammo = weapon.getCurrentAmmo();
        }
    }
}
