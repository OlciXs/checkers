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

    class Observer {
        -Board board
        +Observer()
        +getBoard() Board
        +captureObserver(int fromRow, int fromCol, int toRow, int toCol, boolean turn) boolean
        +moveObserver(int fromRow, int fromCol, int toRow, int toCol, boolean turn) boolean
        -basicChecks(int fromRow, int fromCol, int toRow, int toCol, boolean turn) void
    }

    class GameSession {
        -Observer observer
        -boolean turn
        +getBoard() Board
        +getTurn() boolean
        +turnName() String
        +applyMove(int fromRow, int fromColum, int toRow, int toColumn) void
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
        +getMessage() String
    }

    Exception <|-- GameException

    GameSession *-- Observer : observer
    Observer *-- Board : board
    Board "1" *-- "32" Field : fields
    Field "1" o-- "0..1" Piece : piece
    GameException --> ErrorType : type

    Board ..> Piece : tworzy w decode
    Observer ..> GameException : rzuca
    GameSession ..> GameException : rzuca
    MoveValidator ..> GameException : rzuca
    MoveValidator ..> ErrorType : używa
```