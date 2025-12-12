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
        try {
            DatagramSocket socket = new DatagramSocket();
            socket.setBroadcast(true);
            byte[] buffer = new byte[1024];
            
            while (running) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                
                String message = new String(packet.getData(), 0, packet.getLength());
                if (NetworkManager.BROADCAST_MESSAGE.equals(message)) {
                    sendDiscoveryResponse(packet.getAddress(), packet.getPort());
                }
            }
        } catch (IOException e) {
            Gdx.app.error("Server", "Broadcast receiver error", e);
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
        private boolean connected;
        
        public ClientHandler(Socket socket) {
            this.socket = socket;
            this.json = new Json();
            this.connected = true;
        }
        
        @Override
        public void run() {
            try {
                while (connected && !socket.isClosed()) {
                    // Handle client communication
                    // This is a simplified version - in a real implementation,
                    // you'd want proper message handling and protocol
                    
                    Thread.sleep(100); // Prevent busy waiting
                }
            } catch (Exception e) {
                Gdx.app.error("Server", "Client handler error", e);
            } finally {
                disconnect();
            }
        }
        
        public void sendMessage(String message) {
            try {
                socket.getOutputStream().write(message.getBytes());
                socket.getOutputStream().flush();
            } catch (IOException e) {
                Gdx.app.error("Server", "Failed to send message to client", e);
                disconnect();
            }
        }
        
        public void disconnect() {
            connected = false;
            try {
                if (!socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                Gdx.app.error("Server", "Error closing client socket", e);
            }
            clients.remove(this);
        }
        
        public boolean isConnected() {
            return connected && !socket.isClosed();
        }
    }
}