package io.github.necrashter.natural_revenge.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.Json;
import io.github.necrashter.natural_revenge.network.NetworkManager.NetworkMessage;
import io.github.necrashter.natural_revenge.network.NetworkManager.PlayerData;

import java.io.IOException;
import java.net.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private final int port;
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private volatile boolean running = false;
    private final CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private NetworkManager networkManager;
    
    public Server(int port) {
        this.port = port;
        this.networkManager = NetworkManager.getInstance();
        this.threadPool = Executors.newCachedThreadPool();
    }
    
    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        
        // Start server thread
        threadPool.execute(this::serverLoop);
        
        // Start broadcast receiver for discovery
        threadPool.execute(this::startBroadcastReceiver);
        
        Gdx.app.log("Server", "Server started on port " + port);
    }
    
    private void serverLoop() {
        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                clients.add(clientHandler);
                threadPool.execute(clientHandler);
                
                Gdx.app.log("Server", "New client connected: " + clientSocket.getRemoteSocketAddress());
                
            } catch (IOException e) {
                if (running) {
                    Gdx.app.error("Server", "Error accepting client connection", e);
                }
            }
        }
    }
    
    private void startBroadcastReceiver() {
        DatagramSocket socket = null;
        try {
            // Bind to the discovery port to receive broadcast messages
            socket = new DatagramSocket(NetworkManager.DISCOVERY_PORT);
            socket.setBroadcast(true);
            socket.setSoTimeout(1000); // 1 second timeout to allow checking running flag
            byte[] buffer = new byte[1024];

            Gdx.app.log("Server", "Broadcast receiver listening on port " + NetworkManager.DISCOVERY_PORT);

            while (running) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);

                    String message = new String(packet.getData(), 0, packet.getLength());
                    if (NetworkManager.BROADCAST_MESSAGE.equals(message)) {
                        Gdx.app.log("Server", "Received discovery request from " + packet.getAddress());
                        sendDiscoveryResponse(packet.getAddress(), packet.getPort());
                    }
                } catch (SocketTimeoutException e) {
                    // Timeout is expected, continue loop to check running flag
                }
            }
        } catch (IOException e) {
            if (running) {
                Gdx.app.error("Server", "Broadcast receiver error", e);
            }
        } finally {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        }
    }
    
    private void sendDiscoveryResponse(InetAddress address, int port) {
        try {
            Json json = new Json();
            NetworkManager.ServerInfo serverInfo = new NetworkManager.ServerInfo(
                InetAddress.getLocalHost().getHostAddress(),
                networkManager.getLocalPlayerNickname() + "'s Server",
                this.port,
                clients.size() + 1, // Include server host
                8 // Max players
            );
            
            String response = json.toJson(serverInfo);
            byte[] buffer = response.getBytes();
            
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, address, port);
            DatagramSocket socket = new DatagramSocket();
            socket.send(packet);
            socket.close();
            
        } catch (Exception e) {
            Gdx.app.error("Server", "Failed to send discovery response", e);
        }
    }
    
    public void broadcastMessage(NetworkMessage message) {
        Json json = new Json();
        String messageJson = json.toJson(message);
        
        for (ClientHandler client : clients) {
            if (client.isConnected()) {
                client.sendMessage(messageJson);
            }
        }
    }
    
    public void stop() {
        running = false;
        
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            Gdx.app.error("Server", "Error closing server socket", e);
        }
        
        for (ClientHandler client : clients) {
            client.disconnect();
        }
        clients.clear();
        
        threadPool.shutdown();
    }
    
    private class ClientHandler implements Runnable {
        private final Socket socket;
        private final Json json;
        private volatile boolean connected;
        private String clientPlayerId;

        public ClientHandler(Socket socket) {
            this.socket = socket;
            this.json = new Json();
            this.connected = true;
        }

        @Override
        public void run() {
            byte[] buffer = new byte[4096];
            try {
                socket.setSoTimeout(100); // Short timeout for responsive checking

                while (connected && running && !socket.isClosed()) {
                    try {
                        int bytesRead = socket.getInputStream().read(buffer);
                        if (bytesRead == -1) {
                            break; // Connection closed
                        }

                        String messageStr = new String(buffer, 0, bytesRead);
                        try {
                            NetworkMessage message = json.fromJson(NetworkMessage.class, messageStr);
                            handleClientMessage(message);
                        } catch (Exception e) {
                            Gdx.app.error("Server", "Error parsing message from client", e);
                        }
                    } catch (SocketTimeoutException e) {
                        // Timeout is expected, continue loop
                    }
                }
            } catch (Exception e) {
                if (connected && running) {
                    Gdx.app.error("Server", "Client handler error", e);
                }
            } finally {
                disconnect();
            }
        }

        private void handleClientMessage(NetworkMessage message) {
            if (message == null) return;

            switch (message.type) {
                case JOIN_REQUEST:
                    clientPlayerId = message.senderId;
                    String nickname = message.data != null ? message.data.toString() : "Unknown";
                    Gdx.app.log("Server", "Player joined: " + nickname + " (ID: " + clientPlayerId + ")");

                    // Send join response
                    NetworkMessage response = new NetworkMessage(
                        NetworkManager.MessageType.JOIN_RESPONSE,
                        "server",
                        "Welcome!"
                    );
                    sendMessage(json.toJson(response));

                    // Broadcast to other clients that a new player joined
                    NetworkMessage joinNotify = new NetworkMessage(
                        NetworkManager.MessageType.PLAYER_JOIN,
                        message.senderId,
                        message.data
                    );
                    broadcastToOthers(joinNotify, this);
                    break;

                case PLAYER_UPDATE:
                    // Broadcast player update to all other clients
                    broadcastToOthers(message, this);
                    break;

                case HEARTBEAT:
                    // Client responded to heartbeat
                    break;

                default:
                    // Broadcast other messages to all clients
                    broadcastToOthers(message, this);
                    break;
            }
        }

        public void sendMessage(String message) {
            if (!connected || socket.isClosed()) return;

            try {
                socket.getOutputStream().write(message.getBytes());
                socket.getOutputStream().flush();
            } catch (IOException e) {
                Gdx.app.error("Server", "Failed to send message to client", e);
                disconnect();
            }
        }

        public void disconnect() {
            if (!connected) return;

            connected = false;
            try {
                if (!socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                Gdx.app.error("Server", "Error closing client socket", e);
            }

            // Notify other clients about disconnection
            if (clientPlayerId != null) {
                NetworkMessage leaveMessage = new NetworkMessage(
                    NetworkManager.MessageType.PLAYER_LEAVE,
                    clientPlayerId,
                    clientPlayerId
                );
                broadcastMessage(leaveMessage);
            }

            clients.remove(this);
            Gdx.app.log("Server", "Client disconnected");
        }

        public boolean isConnected() {
            return connected && !socket.isClosed();
        }
    }

    private void broadcastToOthers(NetworkMessage message, ClientHandler excludeClient) {
        Json json = new Json();
        String messageJson = json.toJson(message);

        for (ClientHandler client : clients) {
            if (client != excludeClient && client.isConnected()) {
                client.sendMessage(messageJson);
            }
        }
    }
}