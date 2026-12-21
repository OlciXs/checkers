package server;

import java.util.Random;
import java.util.Vector;
import logic.Board;
import logic.Moves;

public class BotPlayer {

    private final boolean color;
    private Random random = new Random();

    public BotPlayer(boolean color) {
        this.color = color;
    }

    public boolean getColor() {
        return color;
    }

    public int[] chooseMove(Board board) {
        
        Vector<int[]> moves = new Moves(board).legalMoves(color);
        if (moves.isEmpty()) return null;
        return moves.get(random.nextInt(moves.size()));
    }
}
