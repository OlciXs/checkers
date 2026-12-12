package server;
import logic.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameRoom
{
    private final GameSession game = new GameSession();
    private final List<ClientHandler> players = new CopyOnWriteArrayList<>();

    public synchronized void join(ClientHandler h) {
        if (players.size() >= 2) { h.send("ERROR Gra jest pelna."); return; }
        h.setColor(!players.isEmpty());        // 1. = białe (false), 2. = czarne (true)
        h.send("COLOR " + (h.getColor() ? "black" : "white"));  // poinformuj o kolorze
        players.add(h);
        if (players.size() == 2) { broadcast("START"); broadcastState(); }
        else h.send("WAITING");
    }

    public synchronized void handleMove(ClientHandler from, String moveText) {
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
            broadcastState();
        } catch (GameException e) {
            from.send("ERROR " + e.getMessage());
        }
    }
    public synchronized void leave(ClientHandler h) { players.remove(h); }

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