package io.github.necrashter.natural_revenge.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.TimeUtils;
import io.github.necrashter.natural_revenge.Main;
import io.github.necrashter.natural_revenge.world.player.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class NetworkManager {
    public static final int DEFAULT_PORT = 25565;
    public static final int DISCOVERY_PORT = 25566;
    public static final String BROADCAST_MESSAGE = "FROGUE_SERVER_DISCOVERY";
    
    private static NetworkManager instance;
    
    public static NetworkManager getInstance() {
        if (instance == null) {
            instance = new NetworkManager();
        }
        return instance;
    }
    
    public enum NetworkMode {
        NONE,
        SERVER,
        CLIENT
    }
    
    public enum MessageType {
        JOIN_REQUEST,
        JOIN_RESPONSE,
        PLAYER_JOIN,
        PLAYER_LEAVE,
        PLAYER_UPDATE,
        PLAYER_ACTION,
        CHAT_MESSAGE,
        HEARTBEAT
    }
    
    public static class NetworkMessage {
        public MessageType type;
        public long timestamp;
        public String senderId;
        public Object data;

        // Default constructor required for JSON deserialization
        public NetworkMessage() {}

        public NetworkMessage(MessageType type, String senderId, Object data) {
            this.type = type;
            this.timestamp = TimeUtils.millis();
            this.senderId = senderId;
            this.data = data;
        }
    }

    public static class PlayerData {
        public String id;
        public String nickname;
        public Vector3 position;
        public Vector3 rotation;
        public float health;
        public long lastUpdate;

        // Default constructor required for JSON deserialization
        public PlayerData() {}

        public PlayerData(String id, String nickname, Vector3 position, Vector3 rotation) {
            this.id = id;
            this.nickname = nickname;
            this.position = position;
            this.rotation = rotation;
            this.health = 100f;
            this.lastUpdate = TimeUtils.millis();
        }
    }
    
    public static class ServerInfo {
        public String host;
        public String nickname;
        public int port;
        public int playerCount;
        public int maxPlayers;

        // Default constructor required for JSON deserialization
        public ServerInfo() {}

        public ServerInfo(String host, String nickname, int port, int playerCount, int maxPlayers) {
            this.host = host;
            this.nickname = nickname;
            this.port = port;
            this.playerCount = playerCount;
            this.maxPlayers = maxPlayers;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            ServerInfo that = (ServerInfo) obj;
            return port == that.port && host != null && host.equals(that.host);
        }

        @Override
        public int hashCode() {
            return (host != null ? host.hashCode() : 0) * 31 + port;
        }
    }
    
    private NetworkMode mode = NetworkMode.NONE;
    private String localPlayerId;
    private String localPlayerNickname;
    
    // Server components
    private Server server;
    private Map<String, PlayerData> connectedPlayers = new ConcurrentHashMap<>();
    
    // Client components
    private Client client;
    private ServerInfo currentServer;
    
    private NetworkManager() {
        this.localPlayerId = UUID.randomUUID().toString();
    }
    
    public void initialize(String nickname) {
        this.localPlayerNickname = nickname;
        connectedPlayers.put(localPlayerId, new PlayerData(localPlayerId, localPlayerNickname, new Vector3(), new Vector3()));
    }
    
    public boolean startServer(int port) {
        try {
            // Stop any existing network connections first
            if (mode == NetworkMode.SERVER) {
                stopServer();
            } else if (mode == NetworkMode.CLIENT) {
                disconnectFromServer();
            }

            server = new Server(port);
            server.start();
            mode = NetworkMode.SERVER;

            Gdx.app.log("NetworkManager", "Server started on port " + port);
            return true;
        } catch (Exception e) {
            Gdx.app.error("NetworkManager", "Failed to start server", e);
            return false;
        }
    }
    
    public void stopServer() {
        if (server != null) {
            server.stop();
            server = null;
        }
        connectedPlayers.clear();
        mode = NetworkMode.NONE;
    }
    
    public boolean connectToServer(ServerInfo serverInfo) {
        try {
            if (mode != NetworkMode.NONE) {
                return false;
            }
            
            client = new Client(serverInfo);
            if (client.connect()) {
                mode = NetworkMode.CLIENT;
                currentServer = serverInfo;
                return true;
            }
            return false;
        } catch (Exception e) {
            Gdx.app.error("NetworkManager", "Failed to connect to server", e);
            return false;
        }
    }
    
    public void disconnectFromServer() {
        if (client != null) {
            client.disconnect();
            client = null;
        }
        currentServer = null;
        mode = NetworkMode.NONE;
    }
    
    public void broadcastPlayerUpdate(Vector3 position, Vector3 rotation, float health) {
        PlayerData playerData = connectedPlayers.get(localPlayerId);
        if (playerData != null) {
            playerData.position = position;
            playerData.rotation = rotation;
            playerData.health = health;
            playerData.lastUpdate = TimeUtils.millis();
            
            NetworkMessage message = new NetworkMessage(MessageType.PLAYER_UPDATE, localPlayerId, playerData);
            sendMessage(message);
        }
    }
    
    public void sendMessage(NetworkMessage message) {
        if (mode == NetworkMode.SERVER && server != null) {
            server.broadcastMessage(message);
        } else if (mode == NetworkMode.CLIENT && client != null) {
            client.sendMessage(message);
        }
    }
    
    public void addRemotePlayer(PlayerData playerData) {
        connectedPlayers.put(playerData.id, playerData);
    }
    
    public void removeRemotePlayer(String playerId) {
        connectedPlayers.remove(playerId);
    }
    
    public Map<String, PlayerData> getAllPlayers() {
        return new HashMap<>(connectedPlayers);
    }
    
    public PlayerData getPlayer(String playerId) {
        return connectedPlayers.get(playerId);
    }
    
    public String getLocalPlayerId() {
        return localPlayerId;
    }
    
    public String getLocalPlayerNickname() {
        return localPlayerNickname;
    }
    
    public NetworkMode getMode() {
        return mode;
    }
    
    public ServerInfo getCurrentServer() {
        return currentServer;
    }
    
    public boolean isHost() {
        return mode == NetworkMode.SERVER;
    }
    
    public boolean isConnected() {
        return mode != NetworkMode.NONE;
    }
}