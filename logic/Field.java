package logic;

class Piece
{
    private boolean color;  // 0 -> white, 1 -> black
    private boolean type;   // 0 -> normal, 1 -> dama
    
    Piece(boolean color, boolean type)
    {
        this.color = color;
        this.type = type;
    }

    public boolean getColor()
    {
        return this.color;
    }

    public boolean getType()
    {
        return this.type;
    }
}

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
