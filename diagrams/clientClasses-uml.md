```mermaid
classDiagram
    direction LR

    class GameClient {
        +main(String[] args)$ void
    }

    class ConsoleView {
        +render(Board board, String turn) void
        +showMessage(String msg) void
    }

    class Board {
        +decode(String encoded)$ Board
    }

    class Socket
    class GameServer {
        <<remote>>
    }

    GameClient ..> ConsoleView : wyświetla stan i komunikaty
    GameClient ..> Board : dekoduje STATE
    GameClient ..> Socket : łączy się z portem 5000
    Socket ..> GameServer : TCP

    note for GameClient "wątek czytający STATE + wątek czytający stdin; wysyła MOVE"
```
