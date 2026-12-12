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

    public void move(int fromRow, int fromCol, int toRow, int toCol)
    {
        Field from = this.fields[fromRow][fromCol];
        Field to   = this.fields[toRow][toCol];


        to.setPiece(from.getPiece());
        from.setPiece(null);
    }

    public void capture(int row, int col)
    {
        this.fields[row][col].setPiece(null);
    }
}
