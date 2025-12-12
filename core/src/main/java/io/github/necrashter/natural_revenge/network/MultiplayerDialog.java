package io.github.necrashter.natural_revenge.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import io.github.necrashter.natural_revenge.Main;

import java.util.List;

public class MultiplayerDialog extends Dialog {
    private TextField nicknameField;
    private Table serverListTable;
    private Label statusLabel;
    private Button refreshButton;
    private Main game;
    
    public MultiplayerDialog(String title, Skin skin, Main game) {
        super(title, skin);
        this.game = game;
        initializeUI();
    }
    
    private void initializeUI() {
        getContentTable().clear();
        
        // Nickname input
        Label nicknameLabel = new Label("Enter your nickname:", Main.skin);
        nicknameField = new TextField("Player" + (int)(Math.random() * 1000), Main.skin);
        nicknameField.setMaxLength(20);
        nicknameField.setFocusTraversal(true);
        
        getContentTable().add(nicknameLabel).pad(5);
        getContentTable().row();
        getContentTable().add(nicknameField).width(200).pad(5);
        getContentTable().row();
        
        // Server list area
        Label serverListLabel = new Label("Available Servers:", Main.skin);
        getContentTable().add(serverListLabel).pad(5);
        getContentTable().row();
        
        serverListTable = new Table();
        ScrollPane scrollPane = new ScrollPane(serverListTable, Main.skin);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);
        getContentTable().add(scrollPane).width(300).height(200).pad(5);
        getContentTable().row();
        
        // Status and buttons
        statusLabel = new Label("Click refresh to find servers", Main.skin);
        statusLabel.setAlignment(Align.center);
        getContentTable().add(statusLabel).pad(5);
        getContentTable().row();
        
        Table buttonTable = new Table();
        refreshButton = new TextButton("Refresh", Main.skin);
        refreshButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                refreshServers();
            }
        });
        
        buttonTable.add(refreshButton).pad(5);
        getContentTable().add(buttonTable);
    }
    
    private void refreshServers() {
        statusLabel.setText("Searching for servers...");
        refreshButton.setDisabled(true);
        
        new Thread(() -> {
            List<NetworkManager.ServerInfo> servers = Client.discoverServers();
            
            // Update UI on main thread
            if (game != null) {
                Gdx.app.postRunnable(() -> {
                    updateServerList(servers);
                    refreshButton.setDisabled(false);
                });
            }
        }).start();
    }
    
    private void updateServerList(List<NetworkManager.ServerInfo> servers) {
        serverListTable.clear();
        
        if (servers.isEmpty()) {
            Label noServers = new Label("No servers found", Main.skin);
            serverListTable.add(noServers).pad(5);
            statusLabel.setText("No servers found on local network");
            return;
        }
        
        for (NetworkManager.ServerInfo server : servers) {
            Table serverRow = new Table();
            serverRow.setBackground(Main.skin.getDrawable("default-rect"));
            
            Label serverLabel = new Label(
                server.nickname + "\n" + server.host + ":" + server.port + 
                " (" + server.playerCount + "/" + server.maxPlayers + " players)", 
                Main.skin
            );
            serverLabel.setAlignment(Align.left);
            
            Button connectButton = new TextButton("Connect", Main.skin);
            connectButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    connectToServer(server);
                }
            });
            
            serverRow.add(serverLabel).expandX().left().pad(5);
            serverRow.add(connectButton).right().pad(5);
            
            serverListTable.add(serverRow).fillX().pad(2);
            serverListTable.row();
        }
        
        statusLabel.setText("Found " + servers.size() + " server(s)");
    }
    
    private void connectToServer(NetworkManager.ServerInfo server) {
        String nickname = nicknameField.getText().trim();
        if (nickname.isEmpty()) {
            nickname = "Player" + (int)(Math.random() * 1000);
        }
        
        NetworkManager networkManager = NetworkManager.getInstance();
        networkManager.initialize(nickname);
        
        if (networkManager.connectToServer(server)) {
            hide();
            // Transition to multiplayer game screen
            if (game != null) {
                game.setScreen(new io.github.necrashter.natural_revenge.MultiplayerGameScreen(game, true));
            }
        } else {
            statusLabel.setText("Failed to connect to server");
        }
    }
    
    @Override
    protected void result(Object object) {
        if (object instanceof Boolean && (Boolean) object) {
            // Host server selected
            String nickname = nicknameField.getText().trim();
            if (nickname.isEmpty()) {
                nickname = "Player" + (int)(Math.random() * 1000);
            }

            NetworkManager networkManager = NetworkManager.getInstance();
            networkManager.initialize(nickname);

            statusLabel.setText("Starting server...");

            if (networkManager.startServer(NetworkManager.DEFAULT_PORT)) {
                Gdx.app.log("MultiplayerDialog", "Server started successfully on port " + NetworkManager.DEFAULT_PORT);
                hide();
                // Transition to multiplayer game screen
                if (game != null) {
                    game.setScreen(new io.github.necrashter.natural_revenge.MultiplayerGameScreen(game, true));
                }
            } else {
                statusLabel.setText("Failed to start server. Port may be in use.");
                Gdx.app.error("MultiplayerDialog", "Failed to start server");
            }
        }
    }
    
    public static MultiplayerDialog createHostDialog(Main game) {
        MultiplayerDialog dialog = new MultiplayerDialog("Host Multiplayer Game", Main.skin, game);
        dialog.getButtonTable().clear();
        
        TextButton hostButton = new TextButton("Host Server", Main.skin);
        hostButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.result(true);
            }
        });
        
        TextButton cancelButton = new TextButton("Cancel", Main.skin);
        cancelButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
            }
        });
        
        dialog.getButtonTable().add(hostButton).pad(5);
        dialog.getButtonTable().add(cancelButton).pad(5);
        
        return dialog;
    }
    
    public static MultiplayerDialog createJoinDialog(Main game) {
        MultiplayerDialog dialog = new MultiplayerDialog("Join Multiplayer Game", Main.skin, game);
        dialog.getButtonTable().clear();
        
        TextButton joinButton = new TextButton("Join Selected", Main.skin);
        joinButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Join logic is handled by the connect button in server list
            }
        });
        
        TextButton cancelButton = new TextButton("Cancel", Main.skin);
        cancelButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
            }
        });
        
        dialog.getButtonTable().add(joinButton).pad(5);
        dialog.getButtonTable().add(cancelButton).pad(5);
        
        return dialog;
    }
}