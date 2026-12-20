package ui;

import logic.Board;
import logic.Field;
import logic.Piece;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.function.Consumer;

public class AwtView implements GameView {
    private final Button[][] squares = new Button[8][8];
    private Label status;
    private Board board;
    private String playerColor;
    private int selectedRow = -1;
    private int selectedCol = -1;

    public AwtView(Consumer<String> moveHandler, Runnable closeHandler) {
        try {
            EventQueue.invokeAndWait(() -> createWindow(moveHandler, closeHandler));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Przerwano uruchamianie okna.", e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Nie udało się uruchomić okna.", e.getCause());
        }
    }

    private void createWindow(Consumer<String> moveHandler, Runnable closeHandler) {
        Frame window = new Frame("Warcaby");
        window.setLayout(new BorderLayout());
        window.setSize(640, 660);
        window.setLocationRelativeTo(null);

        status = new Label("Połączono z serwerem.", Label.CENTER);
        window.add(status, BorderLayout.NORTH);

        Panel boardPanel = new Panel(new GridLayout(9, 9));
        boardPanel.add(new Label("", Label.CENTER));
        for (int col = 0; col < 8; col++) {
            boardPanel.add(new Label(String.valueOf((char) ('A' + col)), Label.CENTER));
        }

        for (int visualRow = 0; visualRow < 8; visualRow++) {
            int boardVisualRow = visualRow;
            int row = 7 - visualRow;
            boardPanel.add(new Label(String.valueOf(row + 1), Label.CENTER));
            for (int col = 0; col < 8; col++) {
                int boardCol = col;
                Button square = new Button((row + col) % 2 == 0 ? "■" : "□");
                square.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 22));
                square.addActionListener(event -> handleSquare(boardVisualRow, boardCol, moveHandler));
                squares[visualRow][col] = square;
                boardPanel.add(square);
            }
        }
        window.add(boardPanel, BorderLayout.CENTER);

        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                window.dispose();
                closeHandler.run();
            }
        });
        window.setVisible(true);
    }

    @Override
    public void render(Board board, String turn) {
        EventQueue.invokeLater(() -> {
            this.board = board;
            selectedRow = -1;
            selectedCol = -1;
            for (int visualRow = 0; visualRow < 8; visualRow++) {
                for (int col = 0; col < 8; col++) {
                    refreshSquare(visualRow, col);
                }
            }
            setStatus("Gra trwa. Tura: " + turn);
        });
    }

    @Override
    public void showMessage(String message) {
        EventQueue.invokeLater(() -> {
            if (message.startsWith("Jesteś: ")) {
                playerColor = message.substring("Jesteś: ".length());
                setStatus("Czekasz na przeciwnika...");
            } else if (message.equals("WAITING")) {
                setStatus("Czekasz na przeciwnika...");
            } else if (message.equals("START")) {
                setStatus("Gra się rozpoczęła.");
            } else if (message.startsWith("Twój przeciwnik wyszedł")) {
                setStatus("Przeciwnik wyszedł. Czekasz na nowego gracza.");
            } else {
                setStatus(message.replace('\n', ' ').trim());
            }
        });
    }

    private void handleSquare(int visualRow, int col, Consumer<String> moveHandler) {
        if (board == null) {
            setStatus("Oczekiwanie na planszę z serwera.");
            return;
        }

        int row = 7 - visualRow;
        Field field = board.getField(row, col);

        if (selectedRow < 0 || (field != null && !field.isEmpty())) {
            if (field == null || field.isEmpty()) {
                setStatus("Kliknij pole z pionkiem.");
                return;
            }
            if (selectedRow >= 0) {
                refreshSquare(selectedRow, selectedCol);
            }
            selectedRow = visualRow;
            selectedCol = col;
            refreshSquare(selectedRow, selectedCol);
            setStatus("Wybrano " + coordinate(visualRow, col) + ". Kliknij pole docelowe.");
            return;
        }

        if (field == null) {
            setStatus("To jasne pole. Wybierz ciemne pole.");
            return;
        }

        String move = coordinate(selectedRow, selectedCol) + "-" + coordinate(visualRow, col);
        int fromRow = selectedRow;
        int fromCol = selectedCol;
        selectedRow = -1;
        selectedCol = -1;
        refreshSquare(fromRow, fromCol);
        setStatus("Wysyłam ruch " + move + "...");
        moveHandler.accept(move);
    }

    private void refreshSquare(int visualRow, int col) {
        int row = 7 - visualRow;
        Button square = squares[visualRow][col];
        square.setLabel(String.valueOf(symbolAt(board, row, col)));
    }

    private char symbolAt(Board board, int row, int col) {
        Field field = board.getField(row, col);
        if (field == null) return '□';
        if (field.isEmpty()) return '■';

        Piece piece = field.getPiece();
        char symbol = piece.getColor() ? 'c' : 'b';
        return piece.getType() ? Character.toUpperCase(symbol) : symbol;
    }

    private String coordinate(int visualRow, int col) {
        return String.valueOf((char) ('A' + col)) + (8 - visualRow);
    }

    private void setStatus(String message) {
        String prefix = playerColor == null ? "" : "Jesteś: " + playerColor + ". ";
        status.setText(prefix + message);
    }
}
