package server;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import logic.*;

public class GameRoom implements GameListener
{
    private final GameSession game = new GameSession();
    private final List<ClientHandler> players = new CopyOnWriteArrayList<>();

    public GameRoom() {
        game.addListener(this);     // Observer: pokój nasłuchuje zmian stanu gry
    }

    public synchronized void join(ClientHandler h) {
        boolean whiteTaken = false, blackTaken = false;
        for (ClientHandler p : players) {
            if (p.getColor()) blackTaken = true;
            else whiteTaken = true;
        }
        if (whiteTaken && blackTaken) { h.send("ERROR Gra jest pelna."); return; }

        h.setColor(whiteTaken);     // wolne białe -> false, inaczej czarne -> true
        h.send("COLOR " + (h.getColor() ? "black" : "white"));  // poinformuj o kolorze
        players.add(h);
        if (players.size() == 2) { broadcast("START"); broadcastState(); }
        else h.send("WAITING");
    }

    public synchronized void handleMove(ClientHandler from, String moveText) {
        if (!players.contains(from)) {
            from.send("ERROR Nie jesteś w grze.");
            return;
        }
        if (players.size() < 2) { from.send("ERROR Poczekaj na drugiego gracza."); return; }

        if (from.getColor() != game.getTurn())
        {
            from.send("ERROR To nie Twoja tura.");
            return;
        }

        try
        {
            int[] c = MoveValidator.validate(moveText);
            game.applyMove(c[0], c[1], c[2], c[3]);
        } catch (GameException e) {
            from.send("ERROR " + e.getMessage());
        }
    }

    // Observer: reagujemy na zmianę stanu gry i rozgłaszamy ją do klientów.
    @Override
    public void onStateChanged(Board board, boolean turn) {
        broadcast("STATE " + (turn ? "black" : "white") + " " + board.encode());
    }

    public synchronized void leave(ClientHandler h) {
        if (players.remove(h) && !players.isEmpty()) {
            broadcast("\nTwój przeciwnik wyszedł. Możesz poczekać na nowego gracza lub wyjść z gry.");
        }
    }

    private void broadcastState()
    {
        String turn = game.getTurn() ? "black" : "white";
        broadcast("STATE " + turn + " " + game.getBoard().encode());
    }

    private void broadcast(String m)
    {
        for (ClientHandler p : players) p.send(m);
    }
}
