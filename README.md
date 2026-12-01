# QuizBattleApp
An Offline Quiz Maker and Host-Client Multiplayer Quiz Game Using Wi-Fi Hotspot

QuizBattle is an Android-based quiz application developed using Kotlin and Jetpack Compose. It provides an interactive platform where users can create their own quizzes, play independently, or compete with other players through a Local Wi-Fi Hotspot.

## Features

- **Create Quiz** – Allows users to create their own quizzes by adding questions and answer choices.
- **Single Player Mode** – Allows users to answer quiz questions independently.
- **Wi-Fi - Hotspot Multiplayer Mode** – Enables players to participate in the same quiz session using separate Android devices.
- **Host and Client System** – Allows one device to create and manage a multiplayer session while other devices join as Clients.
- **Answer Synchronization** – Exchanges submitted answers and game information between connected devices.
- **Score Management** – Handles answer validation and player scoring.
- **Leaderboard** – Displays player rankings based on their scores.
- **Game Results** – Shows the results after completing a quiz.
- **Game History** – Allows users to view their previous game records.
- **Local Data Storage** – Uses Room Database with SQLite for storing application data locally.

## Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Main programming language |
| Jetpack Compose | User interface development |
| Material 3 | UI components and design |
| Room Database | Local database management |
| SQLite | Local data storage |
| TCP Socket | Multiplayer device communication |
| Android Studio | Development environment |
| Gradle | Build automation |

## Multiplayer Architecture

QuizBattle uses a Host-Client architecture for its Wi-Fi - Hotspot Multiplayer feature.

- **Host:** Creates and manages the multiplayer session, controls game progression, validates answers, and manages scores.
- **Client:** Connects to the Host and participates in the multiplayer session.
- **Local Wi-Fi Hotspot:** Provides the network connection between Android devices.
- **TCP Socket Communication:** Enables the exchange of multiplayer game information between the Host and Clients.
- **Room Database:** Each Android device maintains its own local database for storing application records.

### Multiplayer Configuration

| Component | Configuration |
|---|---|
| Network | Local Wi-Fi Hotspot |
| Communication Protocol | TCP |
| Host Connection | ServerSocket |
| Client Connection | Socket |
| Host Port | 47821 |
| Maximum Clients | 3 |
| Total Devices | 4 (1 Host and up to 3 Clients) |

Each Client connects to the Host using its IP address and the Host's listening port, 47821.

## Requirements

- Android Studio
- Android SDK
- Kotlin support
- Android device or emulator
- Local Wi-Fi Hotspot for multiplayer functionality

## Installation and Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/zner07/QuizBattleApp.git
   ```

2. Open the project in Android Studio.
3. Wait for Gradle Sync to complete.
4. Connect an Android device or start an emulator.
5. Run the application using Android Studio.

### Build APK

To generate a debug APK, execute:

```bash
.\gradlew.bat assembleDebug
```

The generated APK will be located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## How to Play Multiplayer

1. Connect the Android devices to the same Local Wi-Fi Hotspot.
2. Open QuizBattle on both devices.
3. On the first device, select the Host option and create a multiplayer session.
4. On the other device, select the Client option.
5. Enter the Host's IP address and connect to the session.
6. Once connected, start the multiplayer game.
7. Players can answer questions using their respective devices.
8. The Host manages game progression, scoring, and results.

## Database Management

QuizBattle uses Room Database, which is built on SQLite, for local data persistence.

Each Android device maintains its own local database. Multiplayer game information is exchanged through TCP Socket communication rather than a shared online database.

## Testing

The application underwent functional testing using physical Android devices.

The following functionalities were tested:

- Host and Client connection through a Local Wi-Fi Hotspot.
- Multiplayer answer synchronization.
- Host-first and Client-first answer submission.
- Score updates and leaderboard behavior.
- Tie handling and game results.
- Application build verification.

Testing was performed using two physical Android devices.

## Future Improvements

- Improve Wi-Fi Hotspot disconnection and recovery handling.
- Conduct additional multiplayer performance and compatibility testing.
- Expand quiz categories and available question sets.
- Enhance the user interface and overall user experience.

## Project Information

| Details | Description |
|---|---|
| Project Name | QuizBattle |
| Platform | Android |
| Package Name | `com.quizbattle.app` |
| Programming Language | Kotlin |
| Development Environment | Android Studio |
| Repository | [QuizBattleApp](https://github.com/zner07/QuizBattleApp) |

## Developers

**Group 11**
**Carilo, Renz Mariz G.**
**Julongbayan, Ivy Emerald**

Developed as a CS312 Final Project.
