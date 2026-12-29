```mermaid
classDiagram
    direction LR

    class GameServer {
        +main(String[] args)$ void
    }

    class ClientHandler {
        -Socket socket
        -GameRoom room
        -PrintWriter out
        -boolean color
        +ClientHandler(Socket socket, GameRoom room)
        +getColor() boolean
        +setColor(boolean color) void
        +run() void
        +send(String msg) void
    }

    class GameRoom {
        <<Observer>>
        -GameSession game
        -List~ClientHandler~ players
        -BotPlayer bot
        -Boolean resignationWinner
        +GameRoom()
        +GameRoom(BotPlayer bot)
        +join(ClientHandler h) void
        +handleMove(ClientHandler from, String moveText) void
        +handleResign(ClientHandler from) void
        +onStateChanged(Board board, boolean turn) void
        +leave(ClientHandler h) void
        -broadcastState() void
        -broadcast(String m) void
        -broadcastResult(GameStatus status, boolean turn) void
        -makeBotMoveIfNeeded() void
    }

    class BotPlayer {
        -boolean color
        -Random random
        +BotPlayer(boolean color)
        +getColor() boolean
        +chooseMove(Board board) int[]
    }

    class GameListener {
        <<interface>>
        +onStateChanged(Board board, boolean turn) void
    }

    class GameSession {
        +getBoard() Board
        +getTurn() boolean
        +getStatus() GameStatus
        +applyMove(int[] path) void
        +endGame(boolean draw) void
    }

    class Board {
        +encode() String
    }

    class MoveParser {
        +parse(String text)$ int[]
    }

    class GameException
    class GameStatus
    class Socket
    class Thread

    Thread <|-- ClientHandler
    GameListener <|.. GameRoom : implementuje
    GameServer ..> GameRoom : tworzy jeden pokój
    GameServer ..> BotPlayer : --bot
    GameServer ..> ClientHandler : uruchamia dla polaczen
    GameRoom *-- GameSession : game
    GameRoom o-- "0..2" ClientHandler : players
    GameRoom --> BotPlayer : bot
    ClientHandler --> GameRoom : komendy i opuszczenie
    ClientHandler --> Socket : socket
    GameRoom ..> MoveParser : parsuje ruch
    GameRoom ..> GameException : obsluguje blad
    GameRoom ..> Board : rozglasza stan
    GameRoom ..> GameStatus : oblicza wynik

    note for GameServer "Port 5000; --bot wybiera tryb człowiek kontra bot"
    note for GameRoom "Wlasciciel stanu: COLOR, WAITING, START, STATE, RESULT, ERROR"
    note for ClientHandler "MOVE <sciezka>, RESIGN oraz wykrycie rozlaczenia"
```
