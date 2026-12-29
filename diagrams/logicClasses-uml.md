```mermaid
classDiagram
    direction LR

    class Board {
        -Field[][] fields
        ~Board()
        +getField(int row, int col) Field
        +move(int fromRow, int fromCol, int toRow, int toCol) void
        +capture(int row, int col) void
        +encode() String
        +decode(String s)$ Board
        -promoteIfNeeded(int row, int col, boolean turn) void
    }

    class Field {
        -Piece piece
        ~Field(boolean empty, boolean color, boolean type)
        +isEmpty() boolean
        +getPiece() Piece
        +setPiece(Piece piece) void
    }

    class Piece {
        -boolean color
        -boolean type
        ~Piece(boolean color, boolean type)
        +getColor() boolean
        +getType() boolean
        +promote() void
    }

    class Moves {
        -Board board
        +Moves(Board board)
        +legalMoves(boolean player) Vector~int[]~
        +validatePath(int[] path, boolean player) int[]
        -validatePathShape(int[] path) void
        -capturedPositions(int[] path) int[]
        -collectCaptures(...) void
        -simpleMoves(boolean player) Vector~int[]~
    }

    class RulesValidator {
        -Board board
        +RulesValidator()
        +getBoard() Board
        +validateCapture(int fromRow, int fromCol, int toRow, int toCol, boolean turn) boolean
        +validateMove(int fromRow, int fromCol, int toRow, int toCol, boolean turn) boolean
        +validateMove(int[] path, boolean turn) boolean
    }

    class MoveParser {
        -MoveParser()
        +parse(String text)$ int[]
    }

    class GameListener {
        <<interface>>
        +onStateChanged(Board board, boolean turn) void
    }

    class GameSession {
        <<Facade>>
        <<Subject>>
        -RulesValidator validator
        -List~GameListener~ listeners
        -Map~String,Integer~ positionCounts
        -boolean turn
        -GameStatus status
        -int quietKingMoves
        +getBoard() Board
        +getTurn() boolean
        +turnName() String
        +getStatus() GameStatus
        +isGameOver() boolean
        +addListener(GameListener listener) void
        +removeListener(GameListener listener) void
        +applyMove(int fromRow, int fromColumn, int toRow, int toColumn) void
        +applyMove(int[] path) void
        +endGame(boolean draw) void
        -notifyListeners(Board board, boolean turn) void
        -recordPosition(Board board, boolean nextTurn) int
        -hasPieces(Board board, boolean player) boolean
    }

    class GameException {
        -ErrorType type
        +GameException(ErrorType type)
        +getType() ErrorType
    }

    class ErrorType {
        <<enumeration>>
        INVALID_FORMAT
        NO_PIECE
        NOT_YOUR_PIECE
        LIGHT_SQUARE
        TARGET_OCCUPIED
        WRONG_DIRECTION
        NOTHING_TO_CAPTURE
        ILLEGAL_MOVE
        YOUR_PIECE
        TWO_PIECES
        GAME_OVER
        -String message
        -ErrorType(String message)
        +getMessage() String
    }

    class GameStatus {
        <<enumeration>>
        ONGOING
        FINISHED
        DRAW
    }

    Exception <|-- GameException

    GameSession *-- RulesValidator : validator
    GameSession o-- "0..*" GameListener : listeners
    GameSession --> GameStatus : status
    RulesValidator *-- Board : board
    RulesValidator ..> Moves : używa
    Moves --> Board : analizuje
    Board "1" *-- "32" Field : fields
    Field "1" o-- "0..1" Piece : piece
    GameException --> ErrorType : type

    Board ..> Piece : tworzy w decode
    Field ..> Piece : tworzy
    GameListener ..> Board : otrzymuje
    Moves ..> GameException : rzuca
    GameSession ..> GameException : rzuca
    MoveParser ..> GameException : rzuca

    note for Board "64 znaki: b/c=B/C piona/damka, .=puste, -=jasne"
    note for Moves "Generuje zwykle ruchy i bicia; wybiera najdluzsza sekwencje"
    note for GameSession "Zakonczenie: brak pionow/brak ruchu, poddanie, remis lub 3x powtorzenie"
```
