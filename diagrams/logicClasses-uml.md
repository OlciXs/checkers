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
    }

    class RulesValidator {
        -Board board
        +RulesValidator()
        +getBoard() Board
        +validateCapture(int fromRow, int fromCol, int toRow, int toCol, boolean turn) boolean
        +validateMove(int fromRow, int fromCol, int toRow, int toCol, boolean turn) boolean
        -basicChecks(int fromRow, int fromCol, int toRow, int toCol, boolean turn) void
    }

    class GameListener {
        <<interface>>
        +onStateChanged(Board board, boolean turn) void
    }

    class GameSession {
        <<Facade>>
        -RulesValidator validator
        -List~GameListener~ listeners
        -boolean turn
        +getBoard() Board
        +getTurn() boolean
        +turnName() String
        +addListener(GameListener listener) void
        +removeListener(GameListener listener) void
        +applyMove(int fromRow, int fromColumn, int toRow, int toColumn) void
        -notifyListeners(Board board, boolean turn) void
    }

    class MoveValidator {
        -MoveValidator()
        +validate(String text)$ int[]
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
        -String message
        -ErrorType(String message)
        +getMessage() String
    }

    Exception <|-- GameException

    GameSession o-- "0..*" GameListener : powiadamia
    GameSession *-- RulesValidator : validator
    RulesValidator *-- Board : board
    Board "1" *-- "32" Field : fields
    Field "1" o-- "0..1" Piece : piece
    GameException --> ErrorType : type

    Board ..> Piece : tworzy w decode
    Field ..> Piece : tworzy
    GameListener ..> Board : otrzymuje
    RulesValidator ..> GameException : rzuca
    GameSession ..> GameException : rzuca
    MoveValidator ..> GameException : rzuca
    MoveValidator ..> ErrorType : używa

    note for Board "encode(): b=białe, c=czarne, .=puste ciemne, -=jasne"
    note for GameSession "Subject Observera; applyMove(...) rzuca GameException"
    note for MoveValidator "validate(...) rzuca GameException"
```
