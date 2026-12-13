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
        -GameSession game
        -List~ClientHandler~ players
        +GameRoom()
        +join(ClientHandler h) void
        +handleMove(ClientHandler from, String moveText) void
        +onStateChanged(Board board, boolean turn) void
        +leave(ClientHandler h) void
        -broadcastState() void
        -broadcast(String message) void
    }

    class GameListener {
        <<interface>>
        +onStateChanged(Board board, boolean turn) void
    }

    class GameSession {
        +addListener(GameListener listener) void
        +applyMove(int fromRow, int fromColumn, int toRow, int toColumn) void
        +getTurn() boolean
        +getBoard() Board
    }

    class Board {
        +encode() String
    }

    class MoveValidator {
        +validate(String text)$ int[]
    }

    class GameException
    class Thread

    Thread <|-- ClientHandler
    GameListener <|.. GameRoom
    GameServer ..> GameRoom : tworzy jeden pokoj
    GameServer ..> ClientHandler : uruchamia dla polaczen
    GameRoom *-- GameSession : game
    GameRoom o-- "0..2" ClientHandler : players
    ClientHandler --> GameRoom : obsluguje
    GameSession ..> GameListener : powiadamia
    GameRoom ..> MoveValidator : parsuje ruch
    GameRoom ..> GameException : obsluguje blad ruchu
    GameRoom ..> Board : rozglasza stan
```
