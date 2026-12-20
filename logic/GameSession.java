package logic;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// Facede, subject we wzorcu Observer
public class GameSession {

    private final RulesValidator validator = new RulesValidator();
    private final List<GameListener> listeners = new CopyOnWriteArrayList<>();
    private boolean turn = false;            // false = białe, true = czarne

    public synchronized Board getBoard() { return validator.getBoard(); }
    public synchronized boolean getTurn() { return turn; }
    public synchronized String turnName() { return turn ? "Czarne" : "Białe"; }

    public void addListener(GameListener listener) { listeners.add(listener); }
    public void removeListener(GameListener listener) { listeners.remove(listener); }

    public void applyMove(int fromRow, int fromColumn, int toRow, int toColumn) throws GameException
    {
        applyMove(new int[] { fromRow, fromColumn, toRow, toColumn });
    }

    public void applyMove(int[] path) throws GameException
    {
        Board board;
        boolean currentTurn;

        synchronized (this) {
            validator.validateMove(path, turn);
            turn = !turn;                    // zmiana tury
            board = validator.getBoard();
            currentTurn = turn;
        }

        notifyListeners(board, currentTurn); // powiadom dopiero po udanym ruchu
    }

    private void notifyListeners(Board board, boolean turn) {
        for (GameListener listener : listeners) {
            listener.onStateChanged(board, turn);
        }
    }
}
