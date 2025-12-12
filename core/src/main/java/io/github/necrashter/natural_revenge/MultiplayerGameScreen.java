package io.github.necrashter.natural_revenge;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.TimeUtils;
import io.github.necrashter.natural_revenge.network.NetworkManager;
import io.github.necrashter.natural_revenge.network.NetworkManager.PlayerData;
import io.github.necrashter.natural_revenge.world.GameWorld;
import io.github.necrashter.natural_revenge.world.GameWorldRenderer;
import io.github.necrashter.natural_revenge.world.LowResWorldRenderer;
import io.github.necrashter.natural_revenge.world.entities.RemotePlayer;
import io.github.necrashter.natural_revenge.world.levels.Level1Swamp;

public class MultiplayerGameScreen implements Screen {
    final Main game;
    public final GameWorld world;
    private final GameWorldRenderer worldRenderer;
    private final Stage stage;
    private final Label playerListLabel;
    private final Label connectionStatusLabel;
    private final TextButton disconnectButton;
    private NetworkManager networkManager;
    private long lastUpdateTime;
    
    public MultiplayerGameScreen(final Main game, boolean isHost) {
        this.game = game;
        this.networkManager = NetworkManager.getInstance();
        
        // Initialize world (for now using Level1Swamp, could be made configurable)
        world = new Level1Swamp(game, 1, 1.0f);
        worldRenderer = new LowResWorldRenderer(world);
        
        stage = new Stage(Main.createViewport());
        Gdx.input.setInputProcessor(stage);
        
        // Create UI elements
        createUI();
        
        // Initialize multiplayer world
        initializeMultiplayerWorld();
        
        lastUpdateTime = TimeUtils.millis();
    }
    
    private void createUI() {
        // Player list (top left)
        playerListLabel = new Label("Players: 1", Main.skin);
        Container<Label> playerListContainer = new Container<>(playerListLabel);
        playerListContainer.setFillParent(true);
        playerListContainer.top().left().pad(10);
        stage.addActor(playerListContainer);
        
        // Connection status (top right)
        connectionStatusLabel = new Label(getConnectionStatus(), Main.skin);
        connectionStatusLabel.setAlignment(Align.right);
        Container<Label> statusContainer = new Container<>(connectionStatusLabel);
        statusContainer.setFillParent(true);
        statusContainer.top().right().pad(10);
        stage.addActor(statusContainer);
        
        // Disconnect button (bottom center)
        disconnectButton = new TextButton("Disconnect", Main.skin);
        disconnectButton.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                disconnectFromMultiplayer();
            }
        });
        
        Container<TextButton> disconnectContainer = new Container<>(disconnectButton);
        disconnectContainer.setFillParent(true);
        disconnectContainer.bottom().center().pad(20);
        stage.addActor(disconnectContainer);
    }
    
    private void initializeMultiplayerWorld() {
        // Set up the world for multiplayer
        if (world instanceof Level1Swamp) {
            // Configure level for multiplayer
            // You might want to adjust enemy counts, spawn rates, etc.
        }
    }
    
    private String getConnectionStatus() {
        switch (networkManager.getMode()) {
            case SERVER:
                return "Hosting: " + networkManager.getAllPlayers().size() + " players";
            case CLIENT:
                return "Connected to: " + (networkManager.getCurrentServer() != null ? 
                    networkManager.getCurrentServer().nickname : "Unknown Server");
            default:
                return "Disconnected";
        }
    }
    
    private void updatePlayerList() {
        int playerCount = networkManager.getAllPlayers().size();
        playerListLabel.setText("Players: " + playerCount);
        
        // Update connection status
        connectionStatusLabel.setText(getConnectionStatus());
        
        // Update remote players in world
        updateRemotePlayers();
    }
    
    private void updateRemotePlayers() {
        // Update or create remote player entities
        for (PlayerData playerData : networkManager.getAllPlayers().values()) {
            if (!playerData.id.equals(networkManager.getLocalPlayerId())) {
                RemotePlayer remotePlayer = getRemotePlayer(playerData.id);
                if (remotePlayer != null) {
                    remotePlayer.updateFromNetwork(playerData);
                } else {
                    // Create new remote player
                    remotePlayer = new RemotePlayer(world, playerData);
                    world.octree.add(remotePlayer);
                }
            }
        }
        
        // Remove disconnected players
        // This would require tracking which remote players exist
    }
    
    private RemotePlayer getRemotePlayer(String playerId) {
        // This would need to be implemented to track remote players
        // For now, return null to create new ones
        return null;
    }
    
    private void sendPlayerUpdate() {
        long currentTime = TimeUtils.millis();
        if (currentTime - lastUpdateTime > 100) { // Update every 100ms
            // Get current player position and rotation
            if (world.player != null) {
                Vector3 position = world.player.hitBox.position;
                Vector3 rotation = new Vector3(
                    world.cam.direction.x,
                    world.cam.direction.y,
                    world.cam.direction.z
                );
                float health = world.player.health;
                
                networkManager.broadcastPlayerUpdate(position, rotation, health);
            }
            lastUpdateTime = currentTime;
        }
    }
    
    private void disconnectFromMultiplayer() {
        // Disconnect from network
        networkManager.disconnectFromServer();
        
        // Return to main menu
        game.setScreen(new MenuScreen(game));
        dispose();
    }
    
    @Override
    public void render(float delta) {
        // Update world
        world.update(delta);
        
        // Send player updates
        sendPlayerUpdate();
        
        // Update UI
        updatePlayerList();
        
        // Render world
        world.render();
        
        // Render UI
        stage.draw();
    }
    
    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }
    
    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }
    
    @Override
    public void pause() {
        world.paused = true;
    }
    
    @Override
    public void resume() {
        world.paused = false;
    }
    
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        world.screenResize(width, height);
    }
    
    @Override
    public void dispose() {
        stage.dispose();
        if (networkManager.isConnected()) {
            networkManager.disconnectFromServer();
        }
    }
}