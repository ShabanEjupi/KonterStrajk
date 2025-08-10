package com.konterstrajk.world;

import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.utils.Array;
import com.konterstrajk.entities.Enemy;
import com.konterstrajk.entities.Player;

/**
 * Klasa që menaxhon botën e lojës - World management class
 * Përmban objektet statike si dyshemeja, muret, etj.
 */
public class GameWorld {
    private Array<ModelInstance> worldObjects;
    private Array<Model> models; // Për të mbajtur referencat për dispose
    private Array<BoundingBox> collisionBoxes; // Për kolizionet
    private Array<Enemy> enemies; // Lista e armiqve
    
    public GameWorld() {
        worldObjects = new Array<>();
        models = new Array<>();
        collisionBoxes = new Array<>();
        enemies = new Array<>();
        createWorld();
        spawnEnemies();
    }
    
    private void createWorld() {
        ModelBuilder modelBuilder = new ModelBuilder();
        
        // Krijo dyshemenë (ground)
        createGround(modelBuilder);
        
        // Krijo mure (walls)
        createWalls(modelBuilder);
        
        // Krijo disa objekte dekorative
        createDecorations(modelBuilder);
    }
    
    private void createGround(ModelBuilder modelBuilder) {
        // Dysheme kryesore - ngjyrë më realiste (si beton)
        // Main ground - more realistic color (like concrete)
        Model groundModel = modelBuilder.createBox(60f, 0.2f, 60f,
                new Material(ColorAttribute.createDiffuse(0.6f, 0.6f, 0.65f, 1f)),
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        
        ModelInstance groundInstance = new ModelInstance(groundModel);
        groundInstance.transform.setToTranslation(0, -0.1f, 0);
        
        models.add(groundModel);
        worldObjects.add(groundInstance);
        
        // Shtoj disa pjesë dyshemeje me ngjyra të ndryshme për detaje
        // Add some floor sections with different colors for detail
        Material floorAccent = new Material(ColorAttribute.createDiffuse(0.4f, 0.4f, 0.45f, 1f));
        
        // Vijë qendrore
        Model centerLineModel = modelBuilder.createBox(60f, 0.21f, 1f, floorAccent,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance centerLine = new ModelInstance(centerLineModel);
        centerLine.transform.setToTranslation(0, -0.09f, 0);
        
        models.add(centerLineModel);
        worldObjects.add(centerLine);
        
        // Korniza rreth dyshemesë
        // Border around the floor
        Material borderMaterial = new Material(ColorAttribute.createDiffuse(0.3f, 0.3f, 0.3f, 1f));
        Model borderModel = modelBuilder.createBox(62f, 0.3f, 62f, borderMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance border = new ModelInstance(borderModel);
        border.transform.setToTranslation(0, -0.25f, 0);
        
        models.add(borderModel);
        worldObjects.add(border);
        
        // Shtoj bounding box për dysheme
        collisionBoxes.add(new BoundingBox(new Vector3(-30, -0.2f, -30), new Vector3(30, 0, 30)));
    }
    
    private void createWalls(ModelBuilder modelBuilder) {
        // Material për muret me ngjyra më të dukshme
        Material wallMaterial = new Material(ColorAttribute.createDiffuse(0.8f, 0.7f, 0.6f, 1f)); // Beige
        
        // Krijo një hapësirë të kufizuar 25x25 (pak më e vogël për përvojë më të mirë)
        float wallHeight = 5f;
        float wallThickness = 0.8f;
        float roomSize = 25f;
        
        // Muri i veriut (north wall) - me detaje
        Model northWallModel = modelBuilder.createBox(roomSize, wallHeight, wallThickness, wallMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance northWall = new ModelInstance(northWallModel);
        northWall.transform.setToTranslation(0, wallHeight/2, -roomSize/2);
        
        // Muri i jugut (south wall)  
        Model southWallModel = modelBuilder.createBox(roomSize, wallHeight, wallThickness, wallMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance southWall = new ModelInstance(southWallModel);
        southWall.transform.setToTranslation(0, wallHeight/2, roomSize/2);
        
        // Muri i lindjes (east wall)
        Model eastWallModel = modelBuilder.createBox(wallThickness, wallHeight, roomSize, wallMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance eastWall = new ModelInstance(eastWallModel);
        eastWall.transform.setToTranslation(roomSize/2, wallHeight/2, 0);
        
        // Muri i perëndimit (west wall)
        Model westWallModel = modelBuilder.createBox(wallThickness, wallHeight, roomSize, wallMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance westWall = new ModelInstance(westWallModel);
        westWall.transform.setToTranslation(-roomSize/2, wallHeight/2, 0);
        
        // Shtoj korniza në muret për detaje
        // Add frames to walls for detail
        Material frameMaterial = new Material(ColorAttribute.createDiffuse(0.4f, 0.3f, 0.2f, 1f));
        
        // Frame horizontal në muret
        Model frameHorizontalModel = modelBuilder.createBox(roomSize * 0.8f, 0.2f, 0.1f, frameMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        
        // Frame për murin e veriut
        ModelInstance frameNorth = new ModelInstance(frameHorizontalModel);
        frameNorth.transform.setToTranslation(0, wallHeight * 0.7f, -roomSize/2 + 0.1f);
        
        // Frame për murin e jugut
        ModelInstance frameSouth = new ModelInstance(frameHorizontalModel);
        frameSouth.transform.setToTranslation(0, wallHeight * 0.7f, roomSize/2 - 0.1f);
        
        models.add(northWallModel);
        models.add(southWallModel);
        models.add(eastWallModel);
        models.add(westWallModel);
        models.add(frameHorizontalModel);
        
        worldObjects.add(northWall);
        worldObjects.add(southWall);
        worldObjects.add(eastWall);
        worldObjects.add(westWall);
        worldObjects.add(frameNorth);
        worldObjects.add(frameSouth);
        
        // Shtoj bounding box për kolizionet - më të sakta
        // Add bounding boxes for collisions - more accurate
        collisionBoxes.add(new BoundingBox(new Vector3(-roomSize/2, 0, -roomSize/2-wallThickness/2), 
                                         new Vector3(roomSize/2, wallHeight, -roomSize/2+wallThickness/2))); // North wall
        collisionBoxes.add(new BoundingBox(new Vector3(-roomSize/2, 0, roomSize/2-wallThickness/2), 
                                         new Vector3(roomSize/2, wallHeight, roomSize/2+wallThickness/2)));   // South wall
        collisionBoxes.add(new BoundingBox(new Vector3(roomSize/2-wallThickness/2, 0, -roomSize/2), 
                                         new Vector3(roomSize/2+wallThickness/2, wallHeight, roomSize/2)));  // East wall
        collisionBoxes.add(new BoundingBox(new Vector3(-roomSize/2-wallThickness/2, 0, -roomSize/2), 
                                         new Vector3(-roomSize/2+wallThickness/2, wallHeight, roomSize/2))); // West wall
    }
    
    private void createDecorations(ModelBuilder modelBuilder) {
        // Disa kuba si pengesa/dekoracione
        // Some cubes as obstacles/decorations
        Material crateMaterial = new Material(ColorAttribute.createDiffuse(0.6f, 0.4f, 0.2f, 1f));
        Material metalMaterial = new Material(ColorAttribute.createDiffuse(0.5f, 0.5f, 0.6f, 1f));
        
        // Kuti 1
        Model crateModel1 = modelBuilder.createBox(1f, 1f, 1f, crateMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance crate1 = new ModelInstance(crateModel1);
        crate1.transform.setToTranslation(3f, 0.5f, -3f);
        
        // Kuti 2
        Model crateModel2 = modelBuilder.createBox(1f, 1f, 1f, crateMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance crate2 = new ModelInstance(crateModel2);
        crate2.transform.setToTranslation(-4f, 0.5f, 2f);
        
        // Kuti 3 (më e lartë)
        Model crateModel3 = modelBuilder.createBox(1f, 2f, 1f, crateMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance crate3 = new ModelInstance(crateModel3);
        crate3.transform.setToTranslation(0f, 1f, 5f);
        
        // Shtyllë qendrore
        Material pillarMaterial = new Material(ColorAttribute.createDiffuse(0.8f, 0.8f, 0.8f, 1f));
        Model pillarModel = modelBuilder.createCylinder(0.3f, 3f, 0.3f, 8, pillarMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance pillar = new ModelInstance(pillarModel);
        pillar.transform.setToTranslation(0f, 1.5f, 0f);
        
        // Shtoj disa objekte shtesë për atmosferë
        // Add some additional objects for atmosphere
        
        // Mesa metalike (metal tables)
        Model tableModel = modelBuilder.createBox(2f, 0.1f, 1f, metalMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance table1 = new ModelInstance(tableModel);
        table1.transform.setToTranslation(-6f, 0.8f, -6f);
        
        ModelInstance table2 = new ModelInstance(tableModel);
        table2.transform.setToTranslation(6f, 0.8f, 6f);
        
        // Barrels (fuçi)
        Model barrelModel = modelBuilder.createCylinder(0.4f, 1.5f, 0.4f, 12, crateMaterial,
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ModelInstance barrel1 = new ModelInstance(barrelModel);
        barrel1.transform.setToTranslation(-7f, 0.75f, 0f);
        
        ModelInstance barrel2 = new ModelInstance(barrelModel);
        barrel2.transform.setToTranslation(7f, 0.75f, -2f);
        
        models.add(crateModel1);
        models.add(crateModel2);
        models.add(crateModel3);
        models.add(pillarModel);
        models.add(tableModel);
        models.add(barrelModel);
        
        worldObjects.add(crate1);
        worldObjects.add(crate2);
        worldObjects.add(crate3);
        worldObjects.add(pillar);
        worldObjects.add(table1);
        worldObjects.add(table2);
        worldObjects.add(barrel1);
        worldObjects.add(barrel2);
        
        // Shtoj collision boxes për objekte
        // Add collision boxes for objects
        collisionBoxes.add(new BoundingBox(new Vector3(2.5f, 0, -3.5f), new Vector3(3.5f, 1, -2.5f))); // Crate 1
        collisionBoxes.add(new BoundingBox(new Vector3(-4.5f, 0, 1.5f), new Vector3(-3.5f, 1, 2.5f))); // Crate 2
        collisionBoxes.add(new BoundingBox(new Vector3(-0.5f, 0, 4.5f), new Vector3(0.5f, 2, 5.5f))); // Crate 3
        collisionBoxes.add(new BoundingBox(new Vector3(-0.3f, 0, -0.3f), new Vector3(0.3f, 3, 0.3f))); // Pillar
        
        // Additional object collision boxes
        collisionBoxes.add(new BoundingBox(new Vector3(-7f, 0, -7f), new Vector3(-5f, 1, -5f))); // Table 1
        collisionBoxes.add(new BoundingBox(new Vector3(5f, 0, 5f), new Vector3(7f, 1, 7f))); // Table 2
        collisionBoxes.add(new BoundingBox(new Vector3(-7.4f, 0, -0.4f), new Vector3(-6.6f, 1.5f, 0.4f))); // Barrel 1
        collisionBoxes.add(new BoundingBox(new Vector3(6.6f, 0, -2.4f), new Vector3(7.4f, 1.5f, -1.6f))); // Barrel 2
    }
    
    public void render(ModelBatch modelBatch, Environment environment) {
        for (ModelInstance object : worldObjects) {
            modelBatch.render(object, environment);
        }
        
        // Render enemies
        for (Enemy enemy : enemies) {
            enemy.render(modelBatch, environment);
        }
    }
    
    public void update(float deltaTime, Player player) {
        // Update all enemies
        for (Enemy enemy : enemies) {
            enemy.update(deltaTime, player);
        }
        
        // Remove dead enemies after some time (optional)
        for (int i = enemies.size - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            if (enemy.isDead()) {
                // Mund të heqim armikun pas disa sekondash
                // We can remove enemy after some seconds
                // enemies.removeIndex(i);
                // enemy.dispose();
            }
        }
    }
    
    private void spawnEnemies() {
        // Krijo disa armiq në pozicione të ndryshme
        // Create some enemies in different positions
        enemies.add(new Enemy(new Vector3(8f, 1f, 8f), this));
        enemies.add(new Enemy(new Vector3(-8f, 1f, -8f), this));
        enemies.add(new Enemy(new Vector3(8f, 1f, -8f), this));
        enemies.add(new Enemy(new Vector3(-8f, 1f, 8f), this));
        
        // Shtoj edhe disa armiq më afër
        enemies.add(new Enemy(new Vector3(5f, 1f, 0f), this));
        enemies.add(new Enemy(new Vector3(-5f, 1f, 0f), this));
    }
    
    public void dispose() {
        for (Model model : models) {
            model.dispose();
        }
        for (Enemy enemy : enemies) {
            enemy.dispose();
        }
        models.clear();
        worldObjects.clear();
        enemies.clear();
    }
    
    // Method për të kontrolluar kolizionet (për të ardhmen)
    // Method to check collisions (for future use)
    public boolean checkCollision(Vector3 position, float radius) {
        // Kontrolloj nëse pozicioni i ri ka kolizion me ndonjë objekt
        // Check if new position collides with any object
        BoundingBox playerBox = new BoundingBox(
            new Vector3(position.x - radius, position.y - 0.1f, position.z - radius),
            new Vector3(position.x + radius, position.y + 1.8f, position.z + radius)
        );
        
        for (BoundingBox box : collisionBoxes) {
            if (playerBox.intersects(box)) {
                return true; // Ka kolizion
            }
        }
        
        // Kontrollo kufijtë e botës (jo shumë të ngurtë)
        // Check world boundaries (not too strict)
        float worldBounds = 24f; // Pak më të mëdha se muret
        if (Math.abs(position.x) > worldBounds || Math.abs(position.z) > worldBounds) {
            return true;
        }
        
        return false; // Nuk ka kolizion
    }
    
    // Metoda për të kontrolluar nëse një pozicion është i vlefshëm
    // Method to check if a position is valid (no collision)
    public boolean isPositionValid(Vector3 position, float radius) {
        return !checkCollision(position, radius);
    }
    
    // Getters for game logic
    public Array<Enemy> getEnemies() { return enemies; }
    
    // Method to handle enemy death and rewards
    public void onEnemyKilled(Enemy enemy, Player player) {
        // Jep para kur vrahet armiku
        // Give money when enemy is killed
        player.addMoney(100);
        // Mund të shtojmë edhe municion
        // We can also add ammunition
    }
}
