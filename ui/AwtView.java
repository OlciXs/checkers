package ui;

import logic.Board;
import logic.Field;
import logic.Moves;
import logic.Piece;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextArea;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JOptionPane;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.lang.reflect.InvocationTargetException;
import java.util.function.Consumer;
import java.util.Vector;

public class AwtView implements GameView {
    private static final Color PURPLE = new Color(111, 66, 193);
    private static final Color PANEL_BACKGROUND = new Color(35, 29, 48);
    private static final Color CARD_BACKGROUND = new Color(48, 40, 63);
    private static final Color MUTED_TEXT = new Color(190, 181, 207);
    private static final Color ACCENT = new Color(196, 170, 255);
    private static final Color LEGAL_MOVE = new Color(76, 175, 80);
    private final Button[][] squares = new Button[8][8];
    private final Vector<int[]> legalMoves = new Vector<>();
    private final Deque<String[]> moveHistory = new ArrayDeque<>();
    private final Label[] moveLabels = new Label[10];
    private final Label[] movePlayers = new Label[10];
    private Label playerLabel;
    private Label turnLabel;
    private TextArea messages;
    private Button resignButton;
    private Board board;
    private String playerColor;
    private String currentTurn;
    private boolean myTurn;
    private boolean resultPopupShown;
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
        window.setSize(1040, 760);
        window.setLocationRelativeTo(null);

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

        Panel infoPanel = createInfoPanel(moveHandler);
        window.add(infoPanel, BorderLayout.EAST);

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
            if (this.board != null && currentTurn != null) {
                recordLatestMove(this.board, board, currentTurn);
            }
            this.board = board;
            currentTurn = turn;
            selectedPath = null;
            refreshLegalMoves();
            refreshSquares();
            updateTurnLabel();
            refreshMoveHistory();
            setStatus("Gra trwa.");
        });
    }

    @Override
    public void showMessage(String message) {
        EventQueue.invokeLater(() -> {
            if (message.startsWith("Jesteś: ")) {
                playerColor = message.substring("Jesteś: ".length());
                refreshLegalMoves();
                playerLabel.setText(playerColor.toUpperCase());
                setStatus("Czekasz na przeciwnika...");
            } else if (message.equals("WAITING")) {
                setStatus("Czekasz na przeciwnika...");
            } else if (message.equals("START")) {
                setStatus("Gra się rozpoczęła.");
                resignButton.setEnabled(true);
            } else if (message.equals("RESULT DRAW")) {
                showGameResult("Remis.");
            } else if (message.equals("RESULT WIN")) {
                showGameResult("Wygrana!");
            } else if (message.equals("RESULT LOSS")) {
                showGameResult("Przegrana.");
            } else if (message.startsWith("Twój przeciwnik wyszedł")) {
                setStatus("Przeciwnik wyszedł. Czekasz na nowego gracza.");
            } else {
                setStatus(message.replace('\n', ' ').trim());
            }
        });
    }

    private Panel createInfoPanel(Consumer<String> moveHandler) {
        Panel infoPanel = new Panel(new GridBagLayout());
        infoPanel.setBackground(PANEL_BACKGROUND);
        infoPanel.setPreferredSize(new Dimension(290, 0));

        Panel content = new Panel(new GridBagLayout());
        content.setBackground(PANEL_BACKGROUND);
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.weightx = 1;
        row.insets = new Insets(8, 14, 8, 14);

        Panel playerCard = new Panel(new GridLayout(2, 1, 0, 5));
        playerCard.setBackground(CARD_BACKGROUND);
        Label playerCaption = sectionLabel("TWÓJ KOLOR");
        playerLabel = new Label("ŁĄCZENIE", Label.CENTER);
        playerLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        playerLabel.setForeground(ACCENT);
        playerCard.add(playerCaption);
        playerCard.add(playerLabel);
        content.add(playerCard, row);

        Panel turnCard = new Panel(new GridLayout(2, 1, 0, 5));
        turnCard.setBackground(CARD_BACKGROUND);
        turnCard.add(sectionLabel("TERAZ GRA"));
        turnLabel = new Label("Oczekiwanie na grę", Label.CENTER);
        turnLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        turnLabel.setForeground(Color.WHITE);
        turnCard.add(turnLabel);
        row.gridy = 1;
        content.add(turnCard, row);

        Panel divider = new Panel();
        divider.setBackground(new Color(91, 78, 111));
        divider.setPreferredSize(new Dimension(0, 1));
        row.gridy = 2;
        row.insets = new Insets(8, 14, 4, 14);
        content.add(divider, row);

        Label historyTitle = new Label("OSTATNIE RUCHY", Label.LEFT);
        historyTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        historyTitle.setForeground(Color.WHITE);
        row.gridy = 3;
        row.insets = new Insets(15, 14, 2, 14);
        content.add(historyTitle, row);

        Panel historyPanel = new Panel(new GridLayout(10, 1, 0, 3));
        historyPanel.setBackground(PANEL_BACKGROUND);
        for (int i = 0; i < moveLabels.length; i++) {
            Panel moveRow = new Panel(new BorderLayout(8, 0));
            moveRow.setBackground(CARD_BACKGROUND);
            moveLabels[i] = new Label("-");
            moveLabels[i].setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
            moveLabels[i].setForeground(Color.WHITE);
            movePlayers[i] = new Label(" ");
            movePlayers[i].setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            movePlayers[i].setForeground(MUTED_TEXT);
            moveRow.add(moveLabels[i], BorderLayout.WEST);
            moveRow.add(movePlayers[i], BorderLayout.EAST);
            historyPanel.add(moveRow);
        }
        row.gridy = 4;
        row.weighty = 1;
        row.fill = GridBagConstraints.BOTH;
        row.insets = new Insets(2, 14, 8, 14);
        content.add(historyPanel, row);

        Label messageTitle = new Label("KOMUNIKATY", Label.LEFT);
        messageTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        messageTitle.setForeground(MUTED_TEXT);
        row.gridy = 5;
        row.weighty = 0;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.insets = new Insets(6, 14, 2, 14);
        content.add(messageTitle, row);

        messages = new TextArea("Połączono z serwerem.", 3, 20, TextArea.SCROLLBARS_NONE);
        messages.setEditable(false);
        messages.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        messages.setBackground(CARD_BACKGROUND);
        messages.setForeground(MUTED_TEXT);
        row.gridy = 6;
        row.insets = new Insets(2, 14, 14, 14);
        content.add(messages, row);

        resignButton = new Button("Przyznaj się do porażki");
        resignButton.setEnabled(false);
        resignButton.addActionListener(event -> {
            if (resultPopupShown) return;
            resignButton.setEnabled(false);
            moveHandler.accept("RESIGN");
            showGameResult("Przegrana.");
        });
        row.gridy = 7;
        row.insets = new Insets(2, 14, 14, 14);
        content.add(resignButton, row);

        GridBagConstraints outer = new GridBagConstraints();
        outer.fill = GridBagConstraints.BOTH;
        outer.weightx = 1;
        outer.weighty = 1;
        infoPanel.add(content, outer);
        return infoPanel;
    }

    private Label sectionLabel(String text) {
        Label label = new Label(text, Label.CENTER);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        label.setForeground(MUTED_TEXT);
        return label;
    }

    private void updateTurnLabel() {
        if (turnLabel == null) return;
        boolean isMyTurn = playerColor != null
                && currentTurn.equals(playerColor.equals("czarne") ? "Czarne" : "Białe");
        turnLabel.setText(currentTurn + (isMyTurn ? " · Twoja tura" : " · ruch przeciwnika"));
        turnLabel.setForeground(isMyTurn ? ACCENT : Color.WHITE);
    }

    private void recordLatestMove(Board previous, Board next, String mover) {
        List<int[]> origins = new ArrayList<>();
        List<int[]> destinations = new ArrayList<>();
        boolean movingBlack = mover.equals("Czarne");

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Field before = previous.getField(row, col);
                Field after = next.getField(row, col);
                boolean hadPiece = before != null && !before.isEmpty();
                boolean hasPiece = after != null && !after.isEmpty();
                if (hadPiece && !hasPiece && before.getPiece().getColor() == movingBlack) {
                    origins.add(new int[]{row, col});
                } else if (!hadPiece && hasPiece && after.getPiece().getColor() == movingBlack) {
                    destinations.add(new int[]{row, col});
                }
            }
        }

        for (int[] origin : origins) {
            for (int[] destination : destinations) {
                int rowDistance = Math.abs(origin[0] - destination[0]);
                int colDistance = Math.abs(origin[1] - destination[1]);
                if (rowDistance == colDistance && rowDistance > 0 && rowDistance <= 2) {
                    moveHistory.addFirst(new String[]{
                            coordinateForBoard(origin[0], origin[1]) + "-"
                                    + coordinateForBoard(destination[0], destination[1]),
                            mover
                    });
                    while (moveHistory.size() > 10) moveHistory.removeLast();
                    return;
                }
            }
        }
    }

    private String coordinateForBoard(int row, int col) {
        return String.valueOf((char) ('A' + col)) + (row + 1);
    }

    private void refreshMoveHistory() {
        int index = 0;
        for (String[] move : moveHistory) {
            moveLabels[index].setText(move[0]);
            movePlayers[index].setText(move[1]);
            index++;
        }
        while (index < moveLabels.length) {
            moveLabels[index].setText("—");
            movePlayers[index].setText("");
            index++;
        }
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
        messages.setText(message);
    }

    private void showGameResult(String result) {
        if (resultPopupShown) return;
        resultPopupShown = true;
        resignButton.setEnabled(false);
        setStatus(result);
        JOptionPane.showMessageDialog(null, result, "Koniec gry", JOptionPane.INFORMATION_MESSAGE);
    }
}
