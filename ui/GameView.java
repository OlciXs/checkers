package ui;
import logic.Board;

public interface GameView {
    void render(Board board, String turn);
    void showMessage(String msg);
}