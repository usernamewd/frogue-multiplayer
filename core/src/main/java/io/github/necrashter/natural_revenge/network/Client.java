package io.github.necrashter.natural_revenge.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.Json;
import io.github.necrashter.natural_revenge.network.NetworkManager.NetworkMessage;
import io.github.necrashter.natural_revenge.network.NetworkManager.PlayerData;

import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Client {
    private final NetworkManager.ServerInfo serverInfo;
    private Socket socket;
    private boolean connected;
    private Json json;
    private NetworkManager networkManager;
    private volatile boolean running;
    
    public Client(NetworkManager.ServerInfo serverInfo) {
        this.serverInfo = serverInfo;
        this.json = new Json();
        this.networkManager = NetworkManager.getInstance();
    }
    
    public boolean connect() {
        try {
            socket = new Socket(serverInfo.host, serverInfo.port);
            connected = true;
            running = true;
            
            // Start message handling thread
            new Thread(this::messageLoop).start();
            
            // Send join request
            NetworkMessage joinMessage = new NetworkMessage(
                NetworkManager.MessageType.JOIN_REQUEST,
                networkManager.getLocalPlayerId(),
                networkManager.getLocalPlayerNickname()
            );
            sendMessage(joinMessage);
            
            Gdx.app.log("Client", "Connected to server: " + serverInfo.host + ":" + serverInfo.port);
            return true;
        } catch (IOException e) {
            Gdx.app.error("Client", "Failed to connect to server", e);
            return false;
        }
    }
    
    private void messageLoop() {
        byte[] buffer = new byte[4096];
        
        while (running && connected && socket != null && !socket.isClosed()) {
            try {
                int bytesRead = socket.getInputStream().read(buffer);
                if (bytesRead == -1) {
                    break; // Connection closed
                }
                
                String message = new String(buffer, 0, bytesRead);
                NetworkMessage networkMessage = json.fromJson(NetworkMessage.class, message);
                handleMessage(networkMessage);
                
            } catch (IOException e) {
                if (running) {
                    Gdx.app.error("Client", "Error reading message from server", e);
                    disconnect();
                }
                break;
            } catch (Exception e) {
                Gdx.app.error("Client", "Error parsing message", e);
            }
        }
    }
    
    private void handleMessage(NetworkMessage message) {
        switch (message.type) {
            case JOIN_RESPONSE:
                // Server accepted our join request
                break;
                
            case PLAYER_JOIN:
                PlayerData playerData = (PlayerData) message.data;
                networkManager.addRemotePlayer(playerData);
                Gdx.app.log("Client", "Player joined: " + playerData.nickname);
                break;
                
            case PLAYER_LEAVE:
                String playerId = (String) message.data;
                networkManager.removeRemotePlayer(playerId);
                Gdx.app.log("Client", "Player left: " + playerId);
                break;
                
            case PLAYER_UPDATE:
                PlayerData updatedPlayer = (PlayerData) message.data;
                networkManager.addRemotePlayer(updatedPlayer);
                break;
                
            case HEARTBEAT:
                // Respond to server heartbeat
                NetworkMessage heartbeat = new NetworkMessage(
                    NetworkManager.MessageType.HEARTBEAT,
                    networkManager.getLocalPlayerId(),
                    null
                );
                sendMessage(heartbeat);
                break;
        }
    }
    
    public void sendMessage(NetworkMessage message) {
        if (!connected || socket == null || socket.isClosed()) {
            return;
        }
        
        try {
            String messageJson = json.toJson(message);
            socket.getOutputStream().write(messageJson.getBytes());
            socket.getOutputStream().flush();
        } catch (IOException e) {
            Gdx.app.error("Client", "Failed to send message to server", e);
            disconnect();
        }
    }
    
    public void disconnect() {
        connected = false;
        running = false;
        
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            Gdx.app.error("Client", "Error closing client socket", e);
        }
        
        networkManager.disconnectFromServer();
    }
    
    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }
    
    public static List<NetworkManager.ServerInfo> discoverServers() {
        List<NetworkManager.ServerInfo> servers = new ArrayList<>();

        try {
            DatagramSocket socket = new DatagramSocket();
            socket.setBroadcast(true);

            byte[] message = NetworkManager.BROADCAST_MESSAGE.getBytes();

            // Send broadcast to the discovery port (different from game port)
            DatagramPacket packet = new DatagramPacket(message, message.length,
                InetAddress.getByName("255.255.255.255"), NetworkManager.DISCOVERY_PORT);
            socket.send(packet);

            Gdx.app.log("Client", "Sent discovery broadcast to port " + NetworkManager.DISCOVERY_PORT);

            socket.setSoTimeout(3000); // 3 second timeout

            // Listen for responses
            byte[] buffer = new byte[1024];
            long startTime = System.currentTimeMillis();

            while (System.currentTimeMillis() - startTime < 3000) {
                try {
                    DatagramPacket response = new DatagramPacket(buffer, buffer.length);
                    socket.receive(response);

                    String responseData = new String(response.getData(), 0, response.getLength());
                    Gdx.app.log("Client", "Received discovery response: " + responseData);

                    Json json = new Json();
                    NetworkManager.ServerInfo serverInfo = json.fromJson(NetworkManager.ServerInfo.class, responseData);

                    if (serverInfo != null && !servers.contains(serverInfo)) {
                        servers.add(serverInfo);
                    }
                } catch (SocketTimeoutException e) {
                    break; // No more responses
                }
            }

            socket.close();

        } catch (Exception e) {
            Gdx.app.error("Client", "Server discovery failed", e);
        }

        Gdx.app.log("Client", "Discovery complete. Found " + servers.size() + " server(s)");
        return servers;
    }
}