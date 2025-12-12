---
AIGC:
    ContentProducer: Minimax Agent AI
    ContentPropagator: Minimax Agent AI
    Label: AIGC
    ProduceID: "00000000000000000000000000000000"
    PropagateID: "00000000000000000000000000000000"
    ReservedCode1: 3044022009076194b18ee8c7c65a2d39359b5ecfed666fe0fe565c8ab0c2768f8f44408002207fb3c253703dbfe09efcd451300a0d2728bd7fa466a30be06fd4cbe165e98e02
    ReservedCode2: 304502206d87da11d68ec9f00b342a97943f914e20ac27ca26f39b38fca786244ff4ed8b022100f77b43c190cba6372fe75cfe628d45f7133a683dc93ca0eb8a7ee3ecff1b03b0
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