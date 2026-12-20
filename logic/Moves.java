package logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

// Generator legalnych ruchów oraz jedyne miejsce znające reguły ruchu i bić.
// Format każdej ścieżki w zwracanym Vector<int[]>:
//   {fromRow, fromCol, toRow1, toCol1, toRow2, toCol2, ...}

public class Moves {

    private final Board board;

    public Moves(Board board) {
        this.board = board;
    }

    public synchronized Vector<int[]> legalMoves(boolean player) {
        Board work = Board.decode(board.encode());
        Vector<int[]> captures = new Vector<>();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Field field = work.getField(row, col);
                if (field == null || field.isEmpty()) continue;
                if (field.getPiece().getColor() != player) continue;

                boolean[][] captured = new boolean[8][8];
                Vector<Integer> path = new Vector<>();
                path.add(row);
                path.add(col);
                collectCaptures(work, row, col, player, captured, path, captures);
            }
        }

        if (!captures.isEmpty()) {
            int maxCaptures = 0;
            for (int[] move : captures) {
                maxCaptures = Math.max(maxCaptures, captureCount(move));
            }

            Vector<int[]> longest = new Vector<>();
            for (int[] move : captures) {
                if (captureCount(move) == maxCaptures) {
                    longest.add(move);
                }
            }
            return longest;
        }

        return simpleMoves(player);
    }

    // Sprawdza, czy podana ścieżka jest legalnym ruchem gracza
    public synchronized int[] validatePath(int[] path, boolean player) throws GameException {
        validatePathShape(path);

        int startRow = path[0];
        int startCol = path[1];
        Field start = board.getField(startRow, startCol);
        if (start == null) {
            throw new GameException(ErrorType.LIGHT_SQUARE);
        }
        if (start.isEmpty()) {
            throw new GameException(ErrorType.NO_PIECE);
        }
        if (start.getPiece().getColor() != player) {
            throw new GameException(ErrorType.NOT_YOUR_PIECE);
        }

        Vector<int[]> legal = legalMoves(player);
        for (int[] move : legal) {
            if (samePath(move, path)) {
                return capturedPositions(path);
            }
        }

        // Ścieżka nie jest legalna
        if (path.length > 4) {
            throw new GameException(ErrorType.ILLEGAL_MOVE);
        }

        int toRow = path[2];
        int toCol = path[3];
        Field to = board.getField(toRow, toCol);
        if (to == null) {
            throw new GameException(ErrorType.LIGHT_SQUARE);
        }
        if (!to.isEmpty()) {
            throw new GameException(ErrorType.TARGET_OCCUPIED);
        }

        Piece piece = start.getPiece();
        int dRow = toRow - startRow;
        int dCol = toCol - startCol;

        if (!piece.getType()) { // pionek
            if (Math.abs(dRow) == 1 && Math.abs(dCol) == 1) {
                int direction = player ? -1 : 1;
                if (dRow != direction) {
                    throw new GameException(ErrorType.WRONG_DIRECTION);
                }
                // Ruch poprawny geometrycznie, ale nie ma go na liście legalnych
                throw new GameException(ErrorType.ILLEGAL_MOVE);
            }
            if (Math.abs(dRow) == 2 && Math.abs(dCol) == 2) {
                Field middle = board.getField(startRow + dRow / 2, startCol + dCol / 2);
                if (middle == null || middle.isEmpty()
                        || middle.getPiece().getColor() == player) {
                    throw new GameException(ErrorType.NOTHING_TO_CAPTURE);
                }
                throw new GameException(ErrorType.ILLEGAL_MOVE);
            }
            throw new GameException(ErrorType.ILLEGAL_MOVE);
        }

        // damka
        if (dRow == 0 || Math.abs(dRow) != Math.abs(dCol)) {
            throw new GameException(ErrorType.ILLEGAL_MOVE);
        }

        int stepRow = Integer.signum(dRow);
        int stepCol = Integer.signum(dCol);
        int enemies = 0;
        int r = startRow + stepRow;
        int c = startCol + stepCol;

        while (r != toRow || c != toCol) {
            Field f = board.getField(r, c);
            if (f == null) {
                throw new GameException(ErrorType.ILLEGAL_MOVE);
            }
            if (!f.isEmpty()) {
                if (f.getPiece().getColor() == player) {
                    throw new GameException(ErrorType.YOUR_PIECE);
                }
                enemies++;
                if (enemies > 1) {
                    throw new GameException(ErrorType.TWO_PIECES);
                }
            }
            r += stepRow;
            c += stepCol;
        }

        throw new GameException(ErrorType.ILLEGAL_MOVE);
    }

    private void validatePathShape(int[] path) throws GameException {
        if (path == null || path.length < 4 || path.length % 2 != 0) {
            throw new GameException(ErrorType.ILLEGAL_MOVE);
        }
        for (int i = 0; i < path.length; i += 2) {
            if (!inside(path[i], path[i + 1])) {
                throw new GameException(ErrorType.ILLEGAL_MOVE);
            }
        }
    }

    // wyznacza pola zbitych pionków dla ścieżki
    private int[] capturedPositions(int[] path) {
        Board work = Board.decode(board.encode());
        Piece moving = work.getField(path[0], path[1]).getPiece();
        boolean king = moving.getType();

        List<Integer> captured = new ArrayList<>();
        int curRow = path[0];
        int curCol = path[1];

        for (int i = 2; i < path.length; i += 2) {
            int nextRow = path[i];
            int nextCol = path[i + 1];
            int dRow = nextRow - curRow;
            int dCol = nextCol - curCol;

            if (!king) {
                if (Math.abs(dRow) == 2 && Math.abs(dCol) == 2) {
                    captured.add(curRow + dRow / 2);
                    captured.add(curCol + dCol / 2);
                }
            } else {
                int stepRow = Integer.signum(dRow);
                int stepCol = Integer.signum(dCol);
                int r = curRow + stepRow;
                int c = curCol + stepCol;
                while (r != nextRow || c != nextCol) {
                    Field f = work.getField(r, c);
                    if (f != null && !f.isEmpty()) {
                        captured.add(r);
                        captured.add(c);
                    }
                    r += stepRow;
                    c += stepCol;
                }
            }

            Field from = work.getField(curRow, curCol);
            Field to = work.getField(nextRow, nextCol);
            to.setPiece(from.getPiece());
            from.setPiece(null);

            curRow = nextRow;
            curCol = nextCol;
        }

        int[] result = new int[captured.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = captured.get(i);
        }
        return result;
    }

    private boolean samePath(int[] a, int[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) return false;
        }
        return true;
    }

    // DFS po wielokrotnych biciach
    private void collectCaptures(Board b, int row, int col, boolean player, boolean[][] captured,
         Vector<Integer> path,Vector<int[]> out) {
        Field from = b.getField(row, col);
        if (from == null || from.isEmpty()) return;

        Piece piece = from.getPiece();
        boolean canContinue = false;

        if (!piece.getType()) {
            for (int dr = -1; dr <= 1; dr += 2) {
                for (int dc = -1; dc <= 1; dc += 2) {
                    int midRow = row + dr;
                    int midCol = col + dc;
                    int toRow = row + 2 * dr;
                    int toCol = col + 2 * dc;

                    if (!inside(toRow, toCol)) continue;

                    Field middle = b.getField(midRow, midCol);
                    Field to = b.getField(toRow, toCol);

                    if (middle == null || middle.isEmpty() || captured[midRow][midCol]) continue;
                    if (middle.getPiece().getColor() == player) continue;
                    if (to == null || !to.isEmpty()) continue;

                    // Zbity pionek zostaje na planszy
                    from.setPiece(null);
                    to.setPiece(piece);
                    captured[midRow][midCol] = true;
                    path.add(toRow);
                    path.add(toCol);

                    collectCaptures(b, toRow, toCol, player, captured, path, out);

                    path.remove(path.size() - 1);
                    path.remove(path.size() - 1);
                    captured[midRow][midCol] = false;
                    to.setPiece(null);
                    from.setPiece(piece);

                    canContinue = true;
                }
            }
        } else {
            for (int dr = -1; dr <= 1; dr += 2) {
                for (int dc = -1; dc <= 1; dc += 2) {
                    int r = row + dr;
                    int c = col + dc;

                    while (inside(r, c)) {
                        Field middle = b.getField(r, c);
                        if (middle == null) break;

                        if (!middle.isEmpty()) {
                            if (captured[r][c]) break;
                            if (middle.getPiece().getColor() == player) break;

                            // Pierwszy przeciwnik
                            int landingRow = r + dr;
                            int landingCol = c + dc;
                            while (inside(landingRow, landingCol)) {
                                Field landing = b.getField(landingRow, landingCol);
                                if (landing == null || !landing.isEmpty()) break;

                                from.setPiece(null);
                                landing.setPiece(piece);
                                captured[r][c] = true;
                                path.add(landingRow);
                                path.add(landingCol);

                                collectCaptures(b, landingRow, landingCol, player,
                                        captured, path, out);

                                path.remove(path.size() - 1);
                                path.remove(path.size() - 1);
                                captured[r][c] = false;
                                landing.setPiece(null);
                                from.setPiece(piece);

                                canContinue = true;
                                landingRow += dr;
                                landingCol += dc;
                            }
                            break;
                        }

                        r += dr;
                        c += dc;
                    }
                }
            }
        }

        if (!canContinue && path.size() > 2) {
            int[] move = new int[path.size()];
            for (int i = 0; i < path.size(); i++) {
                move[i] = path.get(i);
            }
            out.add(move);
        }
    }

    private Vector<int[]> simpleMoves(boolean player) {
        Vector<int[]> moves = new Vector<>();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Field from = board.getField(row, col);
                if (from == null || from.isEmpty()) continue;
                if (from.getPiece().getColor() != player) continue;

                if (!from.getPiece().getType()) {
                    int direction = player ? -1 : 1;
                    for (int dc = -1; dc <= 1; dc += 2) {
                        int toRow = row + direction;
                        int toCol = col + dc;
                        if (inside(toRow, toCol)) {
                            Field to = board.getField(toRow, toCol);
                            if (to != null && to.isEmpty()) {
                                moves.add(new int[] { row, col, toRow, toCol });
                            }
                        }
                    }
                } else {
                    for (int dr = -1; dr <= 1; dr += 2) {
                        for (int dc = -1; dc <= 1; dc += 2) {
                            int r = row + dr;
                            int c = col + dc;
                            while (inside(r, c)) {
                                Field to = board.getField(r, c);
                                if (to == null || !to.isEmpty()) break;
                                moves.add(new int[] { row, col, r, c });
                                r += dr;
                                c += dc;
                            }
                        }
                    }
                }
            }
        }

        return moves;
    }

    private boolean inside(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    private int captureCount(int[] path) {
        return path.length / 2 - 1;
    }
}
