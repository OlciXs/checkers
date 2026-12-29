package server;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import logic.*;

public class GameRoom implements GameListener
{
    private final GameSession game = new GameSession();
    private final List<ClientHandler> players = new CopyOnWriteArrayList<>();
    private final BotPlayer bot;
    private Boolean resignationWinner;

    public GameRoom() {
        this(null);
    }

    public GameRoom(BotPlayer bot) {
        this.bot = bot;
        game.addListener(this);     // Observer: pokój nasłuchuje zmian stanu gry
    }

    public synchronized void join(ClientHandler h) {
        if (bot != null) {
            if (!players.isEmpty()) { h.send("ERROR Gra jest pelna."); return; }

            h.setColor(!bot.getColor()); // człowiek gra kolorem przeciwnym do bota
            h.send("COLOR " + (h.getColor() ? "black" : "white"));
            players.add(h);

            broadcast("START");
            broadcastState();
            makeBotMoveIfNeeded(); // bot może zaczynać, jeśli gra białymi
            return;
        }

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
        if (bot == null && players.size() < 2) { from.send("ERROR Poczekaj na drugiego gracza."); return; }

        if (from.getColor() != game.getTurn())
        {
            from.send("ERROR To nie Twoja tura.");
            return;
        }

        try
        {
            int[] path = MoveParser.parse(moveText);
            game.applyMove(path);
        } catch (GameException e) {
            from.send("ERROR " + e.getMessage());
        }
    }

    public synchronized void handleResign(ClientHandler from) {
        if (!players.contains(from) || game.getStatus() != GameStatus.ONGOING) return;
        if (bot == null && players.size() < 2) {
            from.send("ERROR Poczekaj na drugiego gracza.");
            return;
        }

        resignationWinner = !from.getColor();
        game.endGame(false);
    }

    // Observer: reagujemy na zmianę stanu gry i rozgłaszamy ją do klientów.
    @Override
    public void onStateChanged(Board board, boolean turn) {
        broadcast("STATE " + (turn ? "black" : "white") + " " + board.encode());
        GameStatus status = game.getStatus();
        if (status != GameStatus.ONGOING) {
            broadcastResult(status, turn);
            return;
        }
        makeBotMoveIfNeeded();
    }

    private void broadcastResult(GameStatus status, boolean turn) {
        if (status == GameStatus.DRAW) {
            broadcast("RESULT DRAW");
            return;
        }

        boolean winner = resignationWinner == null ? !turn : resignationWinner;
        for (ClientHandler player : players) {
            player.send("RESULT " + (player.getColor() == winner ? "WIN" : "LOSS"));
        }
    }

    private synchronized void makeBotMoveIfNeeded() {
        if (bot == null || game.getTurn() != bot.getColor()) return;

        int[] path = bot.chooseMove(game.getBoard());
        if (path == null) {
            // koniec gry!
            return;
        }

        try {
            game.applyMove(path);
        } catch (GameException e) {
            broadcast("ERROR Bot: " + e.getMessage());
        }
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
