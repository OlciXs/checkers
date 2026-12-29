```mermaid
classDiagram
    direction LR

    class GameClient {
        +main(String[] args)$ void
        -closeSocket(Socket socket)$ void
    }

    class GameView {
        <<interface>>
        +render(Board board, String turn) void
        +showMessage(String msg) void
    }

    class ConsoleView {
        -PrintStream out
        +render(Board board, String turn) void
        +showMessage(String msg) void
    }

    class AwtView {
        -Board board
        -String playerColor
        -Vector~int[]~ legalMoves
        +AwtView(Consumer~String~ moveHandler, Runnable closeHandler)
        +render(Board board, String turn) void
        +showMessage(String msg) void
        -handleSquare(...) void
        -refreshLegalMoves() void
    }

    class Board {
        +decode(String s)$ Board
        +encode() String
    }

    class Socket
    class GameServer {
        <<remote>>
    }

    GameView <|.. ConsoleView
    GameView <|.. AwtView
    GameClient ..> GameView : tworzy wg trybu
    GameClient ..> ConsoleView : --console
    GameClient ..> AwtView : domyslnie GUI
    GameClient ..> Board : dekoduje STATE
    GameClient ..> Socket : TCP port 5000
    Socket ..> GameServer : polaczenie
    ConsoleView ..> Board : wyswietla
    AwtView ..> Board : plansza i ruchy

    note for GameClient "Watek czyta protokol; konsola czyta Scanner, GUI wysyla akcje"
    note for AwtView "Podswietla legalne ruchy i buduje sciezki wielokrotnego bicia"
```
