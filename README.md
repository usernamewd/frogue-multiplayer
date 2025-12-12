---
AIGC:
    ContentProducer: Minimax Agent AI
    ContentPropagator: Minimax Agent AI
    Label: AIGC
    ProduceID: "00000000000000000000000000000000"
    PropagateID: "00000000000000000000000000000000"
    ReservedCode1: 3046022100bdf924a015af4911979bc9e1bc50cc61fc069c8ea649ec47ea28fb2e1539515f02210089efc17c6f37f5d450af17ee4f827976769ad93362f5ff432f8d5c1d38d1704a
    ReservedCode2: 3046022100c9c45f35daf3b92d50e2d5a364ae424c82f3144d7cb3f64742de890de8275eac022100819187f5d342d27b994f3a3d7e59b12d05c78346b54b1b243f5da7bf6c3ce936
---

# Frogue - Multiplayer Edition

A 3D first-person shooter game with frog characters, now featuring local multiplayer support!

## 🎮 Multiplayer Features

### Local Network Multiplayer
- **Host Server**: Create your own game server for other players to join
- **Connect to Server**: Browse and join existing servers on your local network
- **Server Discovery**: Automatic scanning for available servers in your network
- **Player Nicknames**: Each player can set their own nickname
- **Real-time Synchronization**: Player positions, rotations, and actions are synchronized

### How to Play Multiplayer

#### Hosting a Game:
1. Start the game
2. Click **"Host Server"** on the main menu
3. Enter your nickname
4. Click **"Host Server"** to start hosting
5. Wait for other players to connect

#### Joining a Game:
1. Start the game
2. Click **"Connect to Server"** on the main menu
3. Enter your nickname
4. Click **"Refresh"** to scan for available servers
5. Select a server from the list and click **"Connect"**

### Game Features
- **Nickname Display**: See other players' names above their characters
- **Real-time Updates**: Player movements and actions are synchronized in real-time
- **Local Network Only**: Servers are only discoverable on your local network
- **Up to 8 Players**: Support for multiple players in the same game session

## 🛠️ Technical Details

### Network Architecture
- **Server-Client Model**: One player hosts, others connect as clients
- **UDP Broadcasting**: Automatic server discovery using network broadcasts
- **Real-time Communication**: Continuous player state synchronization
- **Lightweight Protocol**: Minimal network overhead for smooth gameplay

### Network Components
- `NetworkManager`: Central networking coordinator
- `Server`: Handles hosting and client connections
- `Client`: Manages connection to host server
- `RemotePlayer`: Represents other players in the game world
- `MultiplayerDialog`: UI for hosting and joining games

## 🎯 Game Controls

### Standard FPS Controls
- **WASD**: Movement
- **Mouse**: Look around
- **Left Click**: Shoot
- **R**: Reload
- **Q/E**: Switch weapons
- **1-6**: Direct weapon selection
- **Space**: Jump

### Multiplayer Specific
- **Player Names**: Automatically displayed above other players
- **Connection Status**: Shown in top-right corner
- **Player List**: Current players shown in top-left corner
- **Disconnect**: Return to main menu anytime

## 🚀 Development

### Building
The project includes automatic Android APK builds via GitHub Actions:
- Push to main branch triggers automatic build
- Both debug and release APKs are generated
- Artifacts are available in GitHub Actions tab

### Network Port
- **Default Port**: 25565
- Make sure this port is open on your firewall for hosting

## 📱 Platforms

- **Desktop**: Full multiplayer support
- **Android**: Multiplayer supported (same local network)
- **Web**: Multiplayer support (limited by browser network restrictions)

## 🎨 Credits

### Original Game
- **Developed for**: libGDX Jam 33
- **Original Authors**: İlker Işık, Ömer Işık

### Multiplayer Implementation
- **Network Architecture**: Custom server-client implementation
- **Real-time Synchronization**: Custom networking layer
- **UI Integration**: Seamless multiplayer menu integration

### Assets
- **3D Models**: Various frog and weapon models from OpenGameArt
- **Sound Effects**: Creative Commons licensed audio
- **Music**: Original compositions (CC-BY-NC-SA 4.0)

## 📄 License

- **Code**: MIT License
- **2D Assets**: Various licenses (see original credits)
- **3D Models**: OpenGameArt and custom models
- **Music**: CC-BY-NC-SA 4.0

---

**Enjoy multiplayer Frogue!** 🐸🎮