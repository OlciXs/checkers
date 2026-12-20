package logic;

public class Piece
{
    private boolean color;  // false -> white, true -> black
    private boolean type;   // false -> normal, true -> dama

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

    public void promote()
    {
        this.type = true;   // true -> dama
    }
}
