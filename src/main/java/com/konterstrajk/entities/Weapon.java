package com.konterstrajk.entities;

import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.math.Vector3;

/**
 * Klasa për armët e lojës - Weapon class
 * Përmban logjikën për armët, modelat dhe veprimet
 */
public class Weapon {
    private Model weaponModel;
    private ModelInstance modelInstance;
    private Vector3 position;
    private Vector3 offset; // Offset nga pozicioni i lojtarit
    
    // Karakteristikat e armës
    private String weaponName;
    private int maxAmmo;
    private int currentAmmo;
    private float damage;
    private float fireRate;
    private float range;
    
    // Animation/state
    private boolean isFiring = false;
    private float recoilTime = 0f;
    private Vector3 originalPosition;
    
    public Weapon(String name, int maxAmmo, float damage, float fireRate, float range) {
        this.weaponName = name;
        this.maxAmmo = maxAmmo;
        this.currentAmmo = maxAmmo;
        this.damage = damage;
        this.fireRate = fireRate;
        this.range = range;
        
        this.position = new Vector3();
        this.offset = new Vector3(0.4f, -0.3f, -0.7f); // Pozicion më i mirë për FPS view
        this.originalPosition = new Vector3();
        
        createWeaponModel();
    }
    
    private void createWeaponModel() {
        ModelBuilder modelBuilder = new ModelBuilder();
        
        // Krijo një model më të detajuar për armën sipas llojit
        // Create more detailed weapon model based on type
        Material weaponMaterial;
        float length, width, height;
        
        // Karakteristikat e ndryshme sipas armës
        if (weaponName.equals("AK-47")) {
            weaponMaterial = new Material(ColorAttribute.createDiffuse(0.15f, 0.15f, 0.15f, 1f)); // Dark metal
            length = 1.0f; width = 0.08f; height = 0.15f;
        } else if (weaponName.equals("M4A1")) {
            weaponMaterial = new Material(ColorAttribute.createDiffuse(0.25f, 0.25f, 0.2f, 1f)); // Military green-ish
            length = 0.9f; width = 0.07f; height = 0.12f;
        } else { // Pistol
            weaponMaterial = new Material(ColorAttribute.createDiffuse(0.1f, 0.1f, 0.1f, 1f)); // Black
            length = 0.4f; width = 0.05f; height = 0.1f;
        }
        
        // Krijo trupin kryesor të armës
        weaponModel = modelBuilder.createBox(width, height, length, weaponMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        
        modelInstance = new ModelInstance(weaponModel);
        
        // Shtoj detaje (grip, trigger guard, etc.) në të ardhmen
        // Add details (grip, trigger guard, etc.) in the future
    }
    
    public void update(float deltaTime, Vector3 playerPosition, Vector3 playerDirection) {
        // Update weapon position relative to player/camera
        position.set(playerPosition);
        
        // Calculate right vector for weapon offset - fix rendering
        Vector3 right = new Vector3(playerDirection).crs(Vector3.Y).nor();
        Vector3 up = new Vector3(right).crs(playerDirection).nor();
        
        // Apply offset - më i dukshëm dhe më real
        Vector3 weaponOffset = new Vector3();
        weaponOffset.add(new Vector3(right).scl(offset.x));      // Right
        weaponOffset.add(new Vector3(up).scl(offset.y));        // Down
        weaponOffset.add(new Vector3(playerDirection).scl(offset.z)); // Forward
        
        position.add(weaponOffset);
        
        // Handle recoil animation
        if (recoilTime > 0) {
            recoilTime -= deltaTime * 3f; // Recoil speed
            if (recoilTime <= 0) {
                recoilTime = 0;
                isFiring = false;
            }
            
            // Apply recoil offset
            Vector3 recoilOffset = new Vector3(playerDirection).nor().scl(-recoilTime * 0.1f);
            position.add(recoilOffset);
        }
        
        // Update model transform
        updateModelTransform(playerDirection);
    }
    
    private void updateModelTransform(Vector3 direction) {
        // Simple positioning without complex rotations that might hide the weapon
        modelInstance.transform.setToTranslation(position);
        
        // Lightweight rotation to face forward - simplified approach
        float angle = (float) Math.atan2(direction.x, direction.z) * 180f / (float) Math.PI;
        modelInstance.transform.rotate(Vector3.Y, angle);
        
        // Ensure weapon is visible and properly oriented
        // Small rotation to show the weapon properly in FPS view
        modelInstance.transform.rotate(Vector3.X, -10f); // Slight downward tilt
        modelInstance.transform.rotate(Vector3.Z, 5f);   // Slight roll for realism
    }
    
    public boolean fire() {
        if (currentAmmo > 0 && !isFiring) {
            currentAmmo--;
            isFiring = true;
            recoilTime = 1f;
            return true;
        }
        return false;
    }
    
    public void reload() {
        currentAmmo = maxAmmo;
        // Në të ardhmen mund të shtojmë animacion të rikarkim
        // In future we can add reload animation
    }
    
    public void render(ModelBatch modelBatch, Environment environment) {
        modelBatch.render(modelInstance, environment);
    }
    
    public void dispose() {
        if (weaponModel != null) {
            weaponModel.dispose();
        }
    }
    
    // Getters
    public String getWeaponName() { return weaponName; }
    public int getCurrentAmmo() { return currentAmmo; }
    public int getMaxAmmo() { return maxAmmo; }
    public float getDamage() { return damage; }
    public float getRange() { return range; }
    public boolean isFiring() { return isFiring; }
    
    // Static factory methods për armë të ndryshme
    // Static factory methods for different weapons
    public static Weapon createAK47() {
        return new Weapon("AK-47", 30, 35f, 10f, 150f);
    }
    
    public static Weapon createM4A1() {
        return new Weapon("M4A1", 30, 30f, 12f, 200f);
    }
    
    public static Weapon createPistol() {
        return new Weapon("Pistol", 12, 25f, 8f, 50f);
    }
}
