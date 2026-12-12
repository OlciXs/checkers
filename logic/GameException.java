package logic;

public class GameException extends Exception {

    private final ErrorType type;

    public GameException(ErrorType type) {
        super(type.getMessage());
        this.type = type;
    }

    public ErrorType getType() { return type; }
}