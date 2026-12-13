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

    class GameServer

    GameClient ..> ConsoleView : wyswietla stan i komunikaty
    GameClient ..> Board : dekoduje stan planszy
    GameClient ..> GameServer : komunikuje sie przez TCP
```
