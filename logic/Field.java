package logic;

public class Field
{
    private Piece piece;

    Field(boolean empty, boolean color, boolean type)
    {
        if (empty) this.piece = null;
        else this.piece = new Piece(color, type);
    }

    public boolean isEmpty()
    {
        return this.piece == null;
    }

    public Piece getPiece()
    {
        return this.piece;
    }
    
    public void setPiece(Piece piece)
    {
        this.piece = piece;
    }
}
