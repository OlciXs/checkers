package logic;

/**
 * Wzorzec Observer: obserwator stanu gry.
 * GameSession (Subject) powiadamia wszystkich zarejestrowanych słuchaczy
 * po każdej udanej zmianie stanu (np. po wykonaniu ruchu).
 */
public interface GameListener {

    /**
     * Wywoływane po zmianie stanu gry.
     *
     * @param board aktualna plansza (stan po ruchu)
     * @param turn  czy teraz kolej czarnych (true) czy białych (false)
     */
    void onStateChanged(Board board, boolean turn);
}
