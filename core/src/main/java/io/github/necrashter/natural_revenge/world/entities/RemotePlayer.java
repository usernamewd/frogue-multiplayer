package io.github.necrashter.natural_revenge.world.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.model.Animation;
import com.badlogic.gdx.graphics.g3d.utils.AnimationController;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import io.github.necrashter.natural_revenge.Main;
import io.github.necrashter.natural_revenge.network.NetworkManager.PlayerData;
import io.github.necrashter.natural_revenge.world.GameWorld;

public class RemotePlayer extends GameEntity {
    private final String playerId;
    private final String nickname;
    private Label nameLabel;
    private AnimationController animationController;
    private long lastUpdateTime;
    public ModelInstance modelInstance;
    
    public RemotePlayer(GameWorld world, PlayerData playerData) {
        super(world, 2.0f, 0.5f); // height=2.0f, radius=0.5f
        this.playerId = playerData.id;
        this.nickname = playerData.nickname;
        this.lastUpdateTime = System.currentTimeMillis();
        
        // Create 3D model instance (reuse frog model or create a simple placeholder)
        modelInstance = new ModelInstance(Main.assets.frogModel, "Armature", "frog");
        
        // Initialize animation controller
        animationController = new AnimationController(modelInstance);
        
        // Create name label for display above player
        nameLabel = new Label(nickname, Main.skin);
        nameLabel.setAlignment(Align.center);
        nameLabel.setFontScale(0.5f); // Make text smaller
        
        // Set initial position
        hitBox.position.set(playerData.position);
        modelInstance.transform.setToTranslation(hitBox.position);
        
        // Set initial rotation
        updateRotation(playerData.rotation);
        
        Gdx.app.log("RemotePlayer", "Created remote player: " + nickname);
    }
    
    public void updateFromNetwork(PlayerData playerData) {
        this.lastUpdateTime = System.currentTimeMillis();
        
        // Update position
        hitBox.position.set(playerData.position);
        modelInstance.transform.setToTranslation(hitBox.position);
        
        // Update rotation
        updateRotation(playerData.rotation);
        
        // Update health (could be used for visual feedback)
        // For now, we just store it
    }
    
    private void updateRotation(Vector3 rotation) {
        // Convert rotation vector to rotation matrix
        // This is a simplified rotation - you might want more sophisticated rotation
        float yaw = MathUtils.atan2(rotation.x, rotation.z) * MathUtils.radiansToDegrees;
        modelInstance.transform.rotate(Vector3.Y, yaw);
    }
    
    public String getPlayerId() {
        return playerId;
    }
    
    public String getNickname() {
        return nickname;
    }
    
    public boolean isActive() {
        return System.currentTimeMillis() - lastUpdateTime < 5000; // 5 second timeout
    }
    
    @Override
    public void update(float delta) {
        super.update(delta);
        
        // Update animation controller
        if (animationController != null) {
            animationController.update(delta);
        }
        
        // Update name label position to follow player
        if (nameLabel != null) {
            // Position the label above the player's head
            Vector3 worldPos = new Vector3(hitBox.position.x, hitBox.position.y + 2, hitBox.position.z);
            Vector3 screenPos = new Vector3();
            world.cam.project(screenPos.set(worldPos));
            
            // Only show label if player is in front of camera and within reasonable distance
            if (screenPos.z > 0 && screenPos.z < 1 && 
                Math.abs(screenPos.x) < Gdx.graphics.getWidth() && 
                Math.abs(screenPos.y) < Gdx.graphics.getHeight()) {
                
                nameLabel.setVisible(true);
                nameLabel.setPosition(
                    screenPos.x - nameLabel.getPrefWidth() / 2, 
                    Gdx.graphics.getHeight() - screenPos.y - nameLabel.getPrefHeight()
                );
            } else {
                nameLabel.setVisible(false);
            }
        }
    }
    
    @Override
    public void render(GameWorld world) {
        super.render(world);
        
        // Render name label
        if (nameLabel != null && isActive()) {
            // We'll need to implement proper UI rendering later
            // For now, just make sure it's positioned correctly
        }
    }
}