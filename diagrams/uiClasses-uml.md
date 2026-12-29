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

    class AwtView {
        -Button[][] squares
        -Vector~int[]~ legalMoves
        -Deque~String[]~ moveHistory
        -Board board
        -String playerColor
        -String currentTurn
        -boolean myTurn
        -boolean resultPopupShown
        -int[] selectedPath
        +AwtView(Consumer~String~ moveHandler, Runnable closeHandler)
        +render(Board board, String turn) void
        +showMessage(String msg) void
        -createWindow(...) void
        -handleSquare(...) void
        -refreshLegalMoves() void
        -refreshSquares() void
        -recordLatestMove(...) void
        -showGameResult(String result) void
    }

    class Board
    class Moves
    class Field
    class Piece

    GameView <|.. ConsoleView : implementuje
    GameView <|.. AwtView : implementuje
    ConsoleView ..> Board : rysuje
    AwtView ..> Board : rysuje i porownuje ruch
    AwtView ..> Moves : pobiera legalne ruchy
    AwtView ..> Field : odczytuje pola
    AwtView ..> Piece : odczytuje pionki

    note for ConsoleView "Plansza 8x8, komunikaty i tura"
    note for AwtView "Panel planszy, podswietlenia, historia, poddanie i popup wyniku"
```
