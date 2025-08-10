package com.konterstrajk.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.konterstrajk.world.GameWorld;

/**
 * Klasa e armikut AI - AI Enemy class
 * Përmban logjikën për lëvizjen dhe veprimet e armiqve
 */
public class Enemy {
    private Vector3 position;
    private Vector3 direction;
    private Vector3 velocity;
    private Vector3 targetPosition; // Pozicioni që po synon
    private GameWorld gameWorld;
    
    // Karakteristikat e armikut
    private float speed = 2f;
    private float health = 100f;
    private float damage = 10f;
    private float detectionRange = 15f;
    private float attackRange = 8f;
    private float enemyRadius = 0.3f;
    
    // AI States
    private EnemyState currentState = EnemyState.PATROL;
    private float stateTimer = 0f;
    private Array<Vector3> patrolPoints;
    private int currentPatrolIndex = 0;
    
    // 3D Model
    private Model enemyModel;
    private ModelInstance modelInstance;
    
    // Combat
    private Player targetPlayer;
    private float lastAttackTime = 0f;
    private float attackCooldown = 2f;
    
    public enum EnemyState {
        PATROL,    // Patrullon zonën
        CHASE,     // Ndjek lojtarin
        ATTACK,    // Sulmon lojtarin
        DEAD       // Vdekur
    }
    
    public Enemy(Vector3 startPosition, GameWorld gameWorld) {
        this.position = new Vector3(startPosition);
        this.direction = new Vector3(0, 0, -1);
        this.velocity = new Vector3();
        this.targetPosition = new Vector3(startPosition);
        this.gameWorld = gameWorld;
        
        // Krijo patrol points rreth pozicionit fillestar
        createPatrolPoints();
        
        createEnemyModel();
    }
    
    private void createPatrolPoints() {
        patrolPoints = new Array<>();
        
        // Krijo disa pika patrullimi rreth pozicionit fillestar
        patrolPoints.add(new Vector3(position.x + 3f, position.y, position.z));
        patrolPoints.add(new Vector3(position.x, position.y, position.z + 3f));
        patrolPoints.add(new Vector3(position.x - 3f, position.y, position.z));
        patrolPoints.add(new Vector3(position.x, position.y, position.z - 3f));
        
        targetPosition.set(patrolPoints.get(0));
    }
    
    private void createEnemyModel() {
        ModelBuilder modelBuilder = new ModelBuilder();
        
        // Krijo një model të kuq për armikun - më i madh për visibilitet
        enemyModel = modelBuilder.createBox(0.8f, 2.0f, 0.8f,
                new Material(ColorAttribute.createDiffuse(0.9f, 0.1f, 0.1f, 1f)), // Bright Red
                VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        
        modelInstance = new ModelInstance(enemyModel);
        updateModelTransform();
    }
    
    public void update(float deltaTime, Player player) {
        this.targetPlayer = player;
        stateTimer += deltaTime;
        lastAttackTime += deltaTime;
        
        // Update AI based on current state
        switch (currentState) {
            case PATROL:
                updatePatrol(deltaTime);
                checkForPlayer();
                break;
            case CHASE:
                updateChase(deltaTime);
                checkAttackRange();
                break;
            case ATTACK:
                updateAttack(deltaTime);
                break;
            case DEAD:
                // Do nothing if dead
                break;
        }
        
        // Update movement
        updateMovement(deltaTime);
        updateModelTransform();
    }
    
    private void updatePatrol(float deltaTime) {
        // Lëviz drejt pikës së patrullimit
        Vector3 directionToTarget = new Vector3(targetPosition).sub(position);
        
        if (directionToTarget.len() < 1f) {
            // Arrit në pikën e patrullimit, shko te tjetra
            currentPatrolIndex = (currentPatrolIndex + 1) % patrolPoints.size;
            targetPosition.set(patrolPoints.get(currentPatrolIndex));
        }
        
        // Lëviz drejt targetit
        direction.set(directionToTarget).nor();
        velocity.set(direction).scl(speed * 0.5f); // Më ngadalë gjatë patrullimit
    }
    
    private void updateChase(float deltaTime) {
        if (targetPlayer != null) {
            Vector3 directionToPlayer = new Vector3(targetPlayer.getPosition()).sub(position);
            directionToPlayer.y = 0; // Mbaj në të njëjtin nivel
            
            // Nëse lojtari është shumë larg, kthehu në patrullim
            if (directionToPlayer.len() > detectionRange * 1.5f) {
                currentState = EnemyState.PATROL;
                return;
            }
            
            direction.set(directionToPlayer).nor();
            velocity.set(direction).scl(speed);
        }
    }
    
    private void updateAttack(float deltaTime) {
        if (targetPlayer != null) {
            Vector3 directionToPlayer = new Vector3(targetPlayer.getPosition()).sub(position);
            directionToPlayer.y = 0;
            
            // Nëse lojtari është jashtë range-it të sulmit, kthehu në chase
            if (directionToPlayer.len() > attackRange) {
                currentState = EnemyState.CHASE;
                return;
            }
            
            // Sulmo nëse ka kaluar cooldown-i
            if (lastAttackTime >= attackCooldown) {
                attackPlayer();
                lastAttackTime = 0f;
            }
            
            // Qëndro i ndalur gjatë sulmit
            velocity.set(0, 0, 0);
            direction.set(directionToPlayer).nor();
        }
    }
    
    private void checkForPlayer() {
        if (targetPlayer != null) {
            Vector3 directionToPlayer = new Vector3(targetPlayer.getPosition()).sub(position);
            directionToPlayer.y = 0;
            
            if (directionToPlayer.len() <= detectionRange) {
                currentState = EnemyState.CHASE;
                Gdx.app.log("Enemy", "Zbulova lojtarin! Duke ndjekur...");
            }
        }
    }
    
    private void checkAttackRange() {
        if (targetPlayer != null) {
            Vector3 directionToPlayer = new Vector3(targetPlayer.getPosition()).sub(position);
            directionToPlayer.y = 0;
            
            if (directionToPlayer.len() <= attackRange) {
                currentState = EnemyState.ATTACK;
                Gdx.app.log("Enemy", "Në range të sulmit! Duke sulmuar...");
            }
        }
    }
    
    private void attackPlayer() {
        if (targetPlayer != null) {
            targetPlayer.takeDamage(damage);
            Gdx.app.log("Enemy", "Sulmova lojtarin për " + damage + " dëmtim!");
        }
    }
    
    private void updateMovement(float deltaTime) {
        if (velocity.len() > 0 && currentState != EnemyState.DEAD) {
            Vector3 newPosition = new Vector3(position).add(new Vector3(velocity).scl(deltaTime));
            
            if (gameWorld == null || gameWorld.isPositionValid(newPosition, enemyRadius)) {
                position.set(newPosition);
            } else {
                // Nëse nuk mund të lëvizë, provo të gjejë rrugë tjetër
                Vector3 altDirection = new Vector3(direction);
                altDirection.rotate(Vector3.Y, 45f); // Rrotulo 45 gradë
                Vector3 altPosition = new Vector3(position).add(altDirection.scl(speed * deltaTime));
                
                if (gameWorld.isPositionValid(altPosition, enemyRadius)) {
                    position.set(altPosition);
                    direction.set(altDirection);
                }
            }
        }
    }
    
    public void takeDamage(float damage) {
        health -= damage;
        if (health <= 0) {
            health = 0;
            currentState = EnemyState.DEAD;
            Gdx.app.log("Enemy", "Armiku vdiq!");
        } else {
            // Nëse merr dëmtim, fillo ta ndjekësh lojtarin
            if (currentState == EnemyState.PATROL) {
                currentState = EnemyState.CHASE;
            }
        }
    }
    
    private void updateModelTransform() {
        modelInstance.transform.setToTranslation(position);
        
        // Rrotulo drejt drejtimit
        if (direction.len() > 0) {
            float angle = (float) Math.atan2(direction.x, direction.z) * 180f / (float) Math.PI;
            modelInstance.transform.rotate(Vector3.Y, angle);
        }
        
        // Nëse është i vdekur, shtrie
        if (currentState == EnemyState.DEAD) {
            modelInstance.transform.rotate(Vector3.Z, 90f);
        }
    }
    
    public void render(ModelBatch modelBatch, Environment environment) {
        if (currentState != EnemyState.DEAD || health > 0) { // Render edhe kur vdekur për pak kohë
            modelBatch.render(modelInstance, environment);
        }
    }
    
    public void dispose() {
        if (enemyModel != null) {
            enemyModel.dispose();
        }
    }
    
    // Getters
    public Vector3 getPosition() { return position; }
    public float getHealth() { return health; }
    public boolean isDead() { return currentState == EnemyState.DEAD; }
    public EnemyState getCurrentState() { return currentState; }
    public float getDetectionRange() { return detectionRange; }
    public float getAttackRange() { return attackRange; }
}
