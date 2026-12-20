package logic;

import java.util.Vector;

// Generator legalnych ruchów dla jednego gracza.

// Format każdego ruchu w zwracanym Vector<int[]>:
//   - zwykły ruch:  {fromRow, fromCol, toRow, toCol}
//   - bicie:        {fromRow, fromCol, toRow1, toCol1, toRow2, toCol2, ...}

public class Moves
{

    private final Board board;

    public Moves(Board board)
    {
        this.board = board;
    }

    public synchronized Vector<int[]> legalMoves(boolean player)
    {
        // kopia planszy
        Board work = Board.decode(board.encode());
        Vector<int[]> captures = new Vector<>();

        for (int row = 0; row < 8; row++)
        {
            for (int col = 0; col < 8; col++)
            {
                Field field = work.getField(row, col);
                if (field == null || field.isEmpty()) continue;
                if (field.getPiece().getColor() != player) continue;

                Vector<Integer> path = new Vector<>();
                path.add(row);
                path.add(col);
                collectCaptures(work, row, col, player, path, captures);
            }
        }

        if (!captures.isEmpty())
        {
            int maxCaptures = 0;
            for (int[] move : captures)
            {
                maxCaptures = Math.max(maxCaptures, captureCount(move));
            }

            Vector<int[]> longest = new Vector<>();
            for (int[] move : captures)
            {
                if (captureCount(move) == maxCaptures)
                {
                    longest.add(move);
                }
            }
            return longest;
        }

        return simpleMoves(player);
    }

    // DFS po wielokrotnych biciach
    private void collectCaptures(Board b, int row, int col, boolean player, Vector<Integer> path, Vector<int[]> out)
    {
        boolean canContinue = false;

        for (int dr = -1; dr <= 1; dr += 2) {
            for (int dc = -1; dc <= 1; dc += 2) {

                int midRow = row + dr;
                int midCol = col + dc;
                int toRow = row + 2 * dr;
                int toCol = col + 2 * dc;

                if (!inside(toRow, toCol)) continue;

                Field from = b.getField(row, col);
                Field middle = b.getField(midRow, midCol);
                Field to = b.getField(toRow, toCol);

                if (from == null || from.isEmpty()) continue;
                if (from.getPiece().getColor() != player) continue;
                if (middle == null || middle.isEmpty()) continue;
                if (middle.getPiece().getColor() == player) continue;
                if (to == null || !to.isEmpty()) continue;

                Piece moving = from.getPiece();
                Piece captured = middle.getPiece();

                // skok na kopii planszy
                from.setPiece(null);
                middle.setPiece(null);
                to.setPiece(moving);

                path.add(toRow);
                path.add(toCol);

                collectCaptures(b, toRow, toCol, player, path, out);

                // cofnij skok
                path.remove(path.size() - 1);
                path.remove(path.size() - 1);

                to.setPiece(null);
                middle.setPiece(captured);
                from.setPiece(moving);

                canContinue = true;
            }
        }

        // zapis zakończonych sekwencji
        if (!canContinue && path.size() > 2) {
            int[] move = new int[path.size()];
            for (int i = 0; i < path.size(); i++) {
                move[i] = path.get(i);
            }
            out.add(move);
        }
    }

    private Vector<int[]> simpleMoves(boolean player)
    {
        Vector<int[]> moves = new Vector<>();
        int direction = player ? -1 : 1;

        for (int row = 0; row < 8; row++)
        {
            for (int col = 0; col < 8; col++)
            {
                Field from = board.getField(row, col);
                if (from == null || from.isEmpty()) continue;
                if (from.getPiece().getColor() != player) continue;

                for (int dc = -1; dc <= 1; dc += 2) {
                    int toRow = row + direction;
                    int toCol = col + dc;

                    if (isLegalSimpleMove(board, row, col, toRow, toCol, player))
                    {
                        moves.add(new int[] { row, col, toRow, toCol });
                    }
                }
            }
        }

        return moves;
    }

    // pojedyńczy ruch
    private boolean isLegalSimpleMove(Board b, int fromRow, int fromCol, int toRow, int toCol, boolean player)
    {
        if (!inside(toRow, toCol)) return false;

        Field from = b.getField(fromRow, fromCol);
        Field to = b.getField(toRow, toCol);

        if (from == null || from.isEmpty()) return false;
        if (from.getPiece().getColor() != player) return false;
        if (to == null || !to.isEmpty()) return false;

        int direction = player ? -1 : 1;
        return toRow - fromRow == direction && Math.abs(toCol - fromCol) == 1;
    }

    // pojedyńcze bicie
    private boolean isLegalCapture(Board b, int fromRow, int fromCol, int toRow, int toCol, boolean player)
    {
        if (!inside(toRow, toCol)) return false;

        Field from = b.getField(fromRow, fromCol);
        Field to = b.getField(toRow, toCol);

        if (from == null || from.isEmpty()) return false;
        if (from.getPiece().getColor() != player) return false;
        if (to == null || !to.isEmpty()) return false;

        int dRow = toRow - fromRow;
        int dCol = toCol - fromCol;
        if (Math.abs(dRow) != 2 || Math.abs(dCol) != 2) return false;

        Field middle = b.getField(fromRow + dRow / 2, fromCol + dCol / 2);
        if (middle == null || middle.isEmpty()) return false;
        if (middle.getPiece().getColor() == player) return false;

        return true;
    }

    private boolean inside(int row, int col)
    {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    private int captureCount(int[] path)
    {
        return path.length / 2 - 1;
    }
}
