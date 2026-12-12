package logic;

public class GameSession {
    private final Observer observer = new Observer();
    private boolean turn = false;            // false = białe, true = czarne

    public synchronized Board getBoard() { return observer.getBoard(); }
    public synchronized boolean getTurn() { return turn; }
    public synchronized String turnName() { return turn ? "Czarne" : "Białe"; }

    // zmienia stan gry
    public synchronized void applyMove(int fromRow, int fromColum, int toRow, int toColumn) throws GameException
    {
        observer.moveObserver(fromRow, fromColum, toRow, toColumn, turn);
        turn = !turn;                        // zmiana tury
    }
}