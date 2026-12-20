package logic;

public class Board
{
    private Field [][] fields;

    Board()
    {
        this.fields = new Field[8][8];

        for (int row = 0; row < 8; row++)
        {
            for (int col = 0; col < 8; col++)
            {
                if ((col + row) % 2 == 0)
                {
                    boolean empty = row >= 3 && row <= 4;
                    boolean color = row >= 5;

                    this.fields[row][col] = new Field(empty, color, false);
                }
            }
        }
    }

    public Field getField(int row, int col)
    {
        return this.fields[row][col];
    }

    private void promoteIfNeeded(int row, int col, boolean turn) {
        // białe (false) idą w dół indeksów do wiersza 7, czarne (true) do wiersza 0
        if (row == (turn ? 0 : 7)) this.getField(row, col).getPiece().promote();
    }

    public void move(int fromRow, int fromCol, int toRow, int toCol)
    {
        Field from = this.fields[fromRow][fromCol];
        Field to   = this.fields[toRow][toCol];
        Piece piece = from.getPiece();

        to.setPiece(piece);
        from.setPiece(null);

        promoteIfNeeded(toRow, toCol, piece.getColor());
    }

    public void capture(int row, int col)
    {
        this.fields[row][col].setPiece(null);
    }

    public String encode() {
    StringBuilder sb = new StringBuilder(64);
    for (int r = 0; r < 8; r++)
        for (int c = 0; c < 8; c++) {
            Field f = fields[r][c];
            if (f == null) sb.append('-');                 // jasne pole
            else if (f.isEmpty()) sb.append('.');          // wolne ciemne
            else {
                Piece p = f.getPiece();
                char ch = p.getColor() ? 'c' : 'b';        // true = czarne, false = białe
                if (p.getType()) ch = Character.toUpperCase(ch); // damka
                sb.append(ch);
            }
        }
    return sb.toString();
    }

    public static Board decode(String s) {
        Board b = new Board();                                 // tworzy ciemne pola
        int i = 0;
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++, i++) {
                Field f = b.fields[r][c];
                if (f == null) continue;                       // jasne — pomijam
                char ch = s.charAt(i);
                if (ch == '.' || ch == '-') f.setPiece(null);
                else {
                    boolean color = (Character.toLowerCase(ch) == 'c'); // 'c' = czarne
                    boolean type  = Character.isUpperCase(ch);
                    f.setPiece(new Piece(color, type));
                }
            }
        return b;
    }
}
