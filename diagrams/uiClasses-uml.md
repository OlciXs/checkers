```mermaid
classDiagram
    direction LR

    class GameView {
        <<interface>>
        +render(Board board, String turn) void
        +showMessage(String msg) void
    }

    class ConsoleView {
        -PrintStream out
        +ConsoleView()
        +ConsoleView(PrintStream out)
        +showMessage(String msg) void
        +render(Board board, String turn) void
        +renderBoard(Board board) String
        -symbolAt(Board board, int row, int col) char
    }

    class Board

    GameView <|.. ConsoleView : implementuje
    GameView ..> Board : wyświetla
    ConsoleView ..> Board : rysuje

    note for ConsoleView "render(): plansza + tura; showMessage(): komunikaty"
```
