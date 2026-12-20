package ui;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.Label;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import logic.Board;

public class AwtView implements GameView {
    private Label status;

    public AwtView(Runnable closeHandler) {
        try {
            EventQueue.invokeAndWait(() -> {
                Frame window = new Frame("Warcaby");
                window.setLayout(new BorderLayout());
                window.setSize(500, 100);
                window.setLocationRelativeTo(null);
                status = new Label("Połączono z serwerem.", Label.CENTER);
                window.add(status, BorderLayout.CENTER);
                window.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent event) {
                        window.dispose();
                        closeHandler.run();
                    }
                });
                window.setVisible(true);
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Przerwano uruchamianie okna.", e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Nie udało się uruchomić okna.", e.getCause());
        }
    }

    @Override
    public void render(Board board, String turn) {
        setStatus("Gra trwa.");
    }

    @Override
    public void showMessage(String message) {
        if (message.equals("WAITING")) {
            setStatus("Czekasz na przeciwnika...");
        } else if (message.equals("START")) {
            setStatus("Gra się rozpoczęła.");
        } else {
            setStatus(message.replace('\n', ' ').trim());
        }
    }

    private void setStatus(String message) {
        EventQueue.invokeLater(() -> status.setText(message));
    }
}
