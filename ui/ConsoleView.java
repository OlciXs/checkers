package ui;
import logic.Board;
import logic.Field;
import logic.Piece;

import java.io.PrintStream;

/**
 * Konsolowa implementacja widoku gry.
 * Odpowiada za dwie rzeczy: wyświetlanie komunikatów oraz rysowanie planszy.
 */
public class ConsoleView implements GameView
{
    private final PrintStream out;

    public ConsoleView()
    {
        this(System.out);
    }

    public ConsoleView(PrintStream out)
    {
        this.out = out;
    }

    // Wyświetla komunikat
    @Override
    public void showMessage(String msg)
    {
        this.out.println(msg);
    }

    @Override
    public void render(Board board, String turn)
    {
        this.out.print(renderBoard(board));
        this.out.println("Tura: " + turn);
    }

    public String renderBoard(Board board)
    {
        StringBuilder sb = new StringBuilder();

        sb.append("\n  A B C D E F G H\n");
        for (int row = 7; row >= 0; row--)
        {
            sb.append(row + 1).append(' ');
            for (int col = 0; col < 8; col++)
            {
                sb.append(symbolAt(board, row, col)).append(' ');
            }
            sb.append('\n');
        }

        return sb.toString();
    }

    // Znak pojedynczego pola: '□' jasne, '■' wolne ciemne, 'c'/'b' pion, 'C'/'B' damka.
    private char symbolAt(Board board, int row, int col)
    {
        Field field = board.getField(row, col);

        if (field == null) return '□';          // jasne pole (pusty prostokąt)
        if (field.isEmpty()) return '■';        // wolne ciemne pole (pełny prostokąt)

        Piece piece = field.getPiece();
        char base = piece.getColor() ? 'c' : 'b';              // true = czarne, false = białe
        return piece.getType() ? Character.toUpperCase(base) : base; // damka = wielka litera
    }
}
