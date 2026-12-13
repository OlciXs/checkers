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
        +GameRoom()
        +join(ClientHandler h) void
        +handleMove(ClientHandler from, String moveText) void
        +onStateChanged(Board board, boolean turn) void
        +leave(ClientHandler h) void
        -broadcastState() void
        -broadcast(String m) void
    }

    class GameListener {
        <<interface>>
        +onStateChanged(Board board, boolean turn) void
    }

    class GameSession {
        +getBoard() Board
        +getTurn() boolean
        +turnName() String
        +addListener(GameListener listener) void
        +removeListener(GameListener listener) void
        +applyMove(int fromRow, int fromColumn, int toRow, int toColumn) void
    }

    class Board {
        +encode() String
    }

    class MoveValidator {
        +validate(String text)$ int[]
    }

    class GameException
    class Socket
    class Thread

    Thread <|-- ClientHandler
    GameListener <|.. GameRoom
    GameSession o-- "0..*" GameListener : powiadamia
    GameServer ..> GameRoom : tworzy jeden pokój
    GameServer ..> ClientHandler : uruchamia dla połączeń
    GameRoom *-- GameSession : game
    GameRoom o-- "0..2" ClientHandler : players
    ClientHandler --> GameRoom : obsługuje
    ClientHandler --> Socket : socket
    GameRoom ..> MoveValidator : parsuje ruch
    GameRoom ..> GameException : obsługuje błąd ruchu
    GameRoom ..> Board : rozgłasza stan

    note for GameServer "port 5000, jeden GameRoom"
    note for GameRoom "handleMove() odrzuca klientów spoza pokoju; onStateChanged() rozgłasza STATE; leave() informuje pozostałego gracza"
    note for ClientHandler "jeden wątek na klienta; czyta MOVE"
```
