package ui;

import logic.Board;
import logic.Field;
import logic.Moves;
import logic.Piece;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Label;
import java.awt.Panel;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.function.Consumer;
import java.util.Vector;

public class AwtView implements GameView {
    private static final Color PURPLE = new Color(111, 66, 193);
    private static final Color LEGAL_MOVE = new Color(76, 175, 80);
    private final Button[][] squares = new Button[8][8];
    private final Vector<int[]> legalMoves = new Vector<>();
    private Label status;
    private Board board;
    private String playerColor;
    private String currentTurn;
    private boolean myTurn;
    private int[] selectedPath;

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
        window.setBackground(PURPLE);
        window.setSize(640, 660);
        window.setLocationRelativeTo(null);

        status = new Label("Połączono z serwerem.", Label.CENTER);
        status.setBackground(PURPLE);
        status.setForeground(Color.WHITE);
        window.add(status, BorderLayout.NORTH);

        Panel boardPanel = new Panel(new GridLayout(9, 9, 2, 2));
        boardPanel.setBackground(Color.BLACK);
        boardPanel.add(axisLabel(""));
        for (int col = 0; col < 8; col++) {
            boardPanel.add(axisLabel(String.valueOf((char) ('A' + col))));
        }

        for (int visualRow = 0; visualRow < 8; visualRow++) {
            int boardVisualRow = visualRow;
            int row = 7 - visualRow;
            boardPanel.add(axisLabel(String.valueOf(row + 1)));
            for (int col = 0; col < 8; col++) {
                int boardCol = col;
                boolean blackSquare = (row + col) % 2 == 0;
                Button square = new Button(" ");
                square.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 22));
                setSquareColors(square, blackSquare, false);
                square.addActionListener(event -> handleSquare(boardVisualRow, boardCol, moveHandler));
                squares[visualRow][col] = square;
                boardPanel.add(square);
            }
        }
        Panel boardBorder = new Panel(new GridBagLayout());
        boardBorder.setBackground(Color.BLACK);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.fill = GridBagConstraints.BOTH;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.insets = new Insets(2, 2, 2, 2);
        boardBorder.add(boardPanel, constraints);
        window.add(boardBorder, BorderLayout.CENTER);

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
            currentTurn = turn;
            selectedPath = null;
            refreshLegalMoves();
            refreshSquares();
            setStatus("Gra trwa. Tura: " + turn);
        });
    }

    @Override
    public void showMessage(String message) {
        EventQueue.invokeLater(() -> {
            if (message.startsWith("Jesteś: ")) {
                playerColor = message.substring("Jesteś: ".length());
                refreshLegalMoves();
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
        if (!myTurn) {
            setStatus("Poczekaj na swoją turę.");
            return;
        }

        int row = 7 - visualRow;
        Field field = board.getField(row, col);
        boolean ownPiece = field != null
                && !field.isEmpty()
                && field.getPiece().getColor() == playerColor.equals("czarne");

        if (selectedPath == null || ownPiece) {
            selectedPath = null;
            if (!ownPiece) {
                setStatus("Kliknij pole ze swoim pionkiem.");
                refreshSquares();
                return;
            }
            if (!hasLegalMoveFrom(row, col)) {
                refreshSquares();
                setStatus("Ten pionek nie ma legalnych ruchów.");
                return;
            }
            selectedPath = new int[] { row, col };
            refreshSquares();
            setStatus("Wybrano " + boardCoordinate(row, col) + ". Kliknij zielone pole docelowe.");
            return;
        }

        int[] candidate = new int[selectedPath.length + 2];
        System.arraycopy(selectedPath, 0, candidate, 0, selectedPath.length);
        candidate[selectedPath.length] = row;
        candidate[selectedPath.length + 1] = col;

        boolean matchingPrefix = false;
        int[] completeMove = null;
        for (int[] move : legalMoves) {
            if (!startsWith(move, candidate)) continue;
            matchingPrefix = true;
            if (move.length == candidate.length) {
                completeMove = move;
            }
        }

        if (!matchingPrefix) {
            setStatus("Nielegalny cel. Wybierz zielone pole.");
            return;
        }

        if (completeMove != null) {
            String move = pathToText(completeMove);
            selectedPath = null;
            refreshSquares();
            setStatus("Wysyłam ruch " + move + "...");
            moveHandler.accept(move);
            return;
        }

        selectedPath = candidate;
        refreshSquares();
        setStatus("Kontynuuj bicie. Kliknij kolejne zielone pole.");
    }

    private void refreshLegalMoves() {
        legalMoves.clear();
        myTurn = board != null
                && playerColor != null
                && currentTurn != null
                && currentTurn.equals(playerColor.equals("czarne") ? "Czarne" : "Białe");
        if (myTurn) {
            legalMoves.addAll(new Moves(board).legalMoves(playerColor.equals("czarne")));
        }
    }

    private void refreshSquares() {
        for (int visualRow = 0; visualRow < 8; visualRow++) {
            for (int col = 0; col < 8; col++) {
                refreshSquare(visualRow, col);
            }
        }
    }

    private boolean hasLegalMoveFrom(int row, int col) {
        for (int[] move : legalMoves) {
            if (move[0] == row && move[1] == col) return true;
        }
        return false;
    }

    private boolean startsWith(int[] move, int[] prefix) {
        if (move.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) {
            if (move[i] != prefix[i]) return false;
        }
        return true;
    }

    private boolean isHighlightedDestination(int row, int col) {
        if (selectedPath == null) {
            for (int[] move : legalMoves) {
                if (move.length >= 4 && move[2] == row && move[3] == col) {
                    return true;
                }
            }
            return false;
        }

        int nextIndex = selectedPath.length;
        for (int[] move : legalMoves) {
            if (move.length > nextIndex + 1
                    && startsWith(move, selectedPath)
                    && move[nextIndex] == row
                    && move[nextIndex + 1] == col) {
                return true;
            }
        }
        return false;
    }

    private void refreshSquare(int visualRow, int col) {
        int row = 7 - visualRow;
        Field field = board.getField(row, col);
        Button square = squares[visualRow][col];
        square.setLabel(String.valueOf(symbolAt(board, row, col)));
        boolean highlighted = isHighlightedDestination(row, col);
        setSquareColors(square, field != null, highlighted);
    }

    private char symbolAt(Board board, int row, int col) {
        Field field = board.getField(row, col);
        if (field == null || field.isEmpty()) return ' ';

        Piece piece = field.getPiece();
        char symbol = piece.getColor() ? 'c' : 'b';
        return piece.getType() ? Character.toUpperCase(symbol) : symbol;
    }

    private Label axisLabel(String text) {
        Label label = new Label(text, Label.CENTER);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        label.setBackground(PURPLE);
        label.setForeground(Color.WHITE);
        return label;
    }

    private void setSquareColors(Button square, boolean blackSquare, boolean highlighted) {
        square.setBackground(highlighted ? LEGAL_MOVE : blackSquare ? Color.BLACK : Color.WHITE);
        square.setForeground(highlighted || !blackSquare ? Color.BLACK : Color.WHITE);
    }

    private String boardCoordinate(int row, int col) {
        return String.valueOf((char) ('A' + col)) + (row + 1);
    }

    private String pathToText(int[] path) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < path.length; i += 2) {
            if (i > 0) text.append('-');
            text.append(boardCoordinate(path[i], path[i + 1]));
        }
        return text.toString();
    }

    private void setStatus(String message) {
        String prefix = playerColor == null ? "" : "Jesteś: " + playerColor + ". ";
        status.setText(prefix + message);
    }
}
