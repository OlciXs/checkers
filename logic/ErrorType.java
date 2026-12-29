package logic;

public enum ErrorType {
    INVALID_FORMAT("Zly format. Uzyj np. A3-B4"),
    NO_PIECE("Na polu startowym nie ma pionka."),
    NOT_YOUR_PIECE("To nie jest Twoj pionek."),
    LIGHT_SQUARE("Pole docelowe jest jasne."),
    TARGET_OCCUPIED("Pole docelowe jest zajete."),
    WRONG_DIRECTION("Zwykly pionek nie moze isc do tylu."),
    NOTHING_TO_CAPTURE("Nie ma tam pionka przeciwnika do zbicia."),
    ILLEGAL_MOVE("Niedozwolony ruch."),
    YOUR_PIECE("Chcesz zbic swojego pionka."),
    TWO_PIECES("Na drodze sa dwa pionki przeciwnika."),
    GAME_OVER("Partia jest juz zakonczona.");

    private final String message;       // rozwinięcie błędu dla gracza

    ErrorType(String message) {         // konstruktor enuma
        this.message = message;
    }

    public String getMessage() { return message; }
}