# Warcaby (checkers) — klient–serwer

Projekt z Technologii Programowania. Iteracja 1: gra w warcaby przez gniazda (sockety),
z **walidacją ruchów po stronie serwera** i **konsolowym interfejsem**.

## Zakres iteracji 1

- klient i serwer komunikują się przez TCP (socket),
- serwer jest autorytatywny: sprawdza poprawność każdego ruchu i pilnuje tury,
- UI konsolowe: komunikaty + rysowanie planszy (bez GUI),
- wejście: współrzędne, np. `A3-B4`,
- reguły:
  1. ustawienie początkowe (12 białych, 12 czarnych, puste rzędy 3–4),
  2. naprzemienne tury,
  3. pionki chodzą o jedno pole do przodu (po skosie),
  4. bicie pojedyncze (skok o dwa pola przez pionek przeciwnika),
  - brak obowiązku bicia (bicie jest opcjonalne).

## Wymagania

- JDK 17+ (wystarczy `javac` / `java`)
- Linux / macOS / Windows (polecenia w README dla terminala)

## Struktura projektu

```
checkers/
├── Main.java                 # gra lokalna (bez sieci) — ten sam silnik
├── logic/                    # reguły gry (wspólne dla klienta i serwera)
│   ├── Board.java            # plansza, ruch, bicie, encode/decode
│   ├── Field.java            # jedno pole (puste / pionek)
│   ├── Piece.java            # pionek (kolor, damka)
│   ├── RulesValidator.java   # walidacja reguł (wydzielona z Observera)
│   ├── GameSession.java      # plansza + tura + Subject (Observer)
│   ├── GameListener.java     # interfejs Observera
│   ├── MoveValidator.java    # parsowanie "A3-B4" -> współrzędne
│   ├── ErrorType.java        # typy błędów
│   └── GameException.java    # wyjątek z komunikatem
├── ui/
│   ├── GameView.java         # interfejs widoku
│   └── ConsoleView.java      # widok konsolowy
├── server/
│   ├── GameServer.java       # nasłuchuje na porcie 5000
│   ├── GameRoom.java         # pokój gry (autorytatywny stan) + Observer
│   └── ClientHandler.java    # wątek obsługi jednego klienta
├── client/
│   └── GameClient.java       # klient konsolowy
├── tests/
│   ├── LogicTests.java       # testy logiki planszy i ruchów
│   ├── LogicUnitTests.java   # testy sesji i kodowania planszy
│   └── ServerTests.java      # testy pokoju i ponownego dołączenia
└── diagrams/                 # diagramy UML (Mermaid)
    ├── logicClasses-uml.md
    ├── serverClasses-uml.md
    ├── clientClasses-uml.md
    ├── uiClasses-uml.md
    ├── gameSessionState-uml.md
    ├── gameRoomState-uml.md
    ├── clientState-uml.md
    └── logicState-uml.md
```

## Kompilacja

Z katalogu `checkers/`:

```bash
javac -d out logic/*.java ui/*.java server/*.java client/*.java tests/*.java Main.java
```

## Uruchomienie

### Wariant 1: gra lokalna (jedna konsola)

```bash
java -cp out Main
```

### Wariant 2: klient–serwer (dwie konsolowe aplikacje)

Serwer (terminal 1):

```bash
java -cp out server.GameServer
```

Klient 1 (terminal 2):

```bash
java -cp out client.GameClient
```

Klient 2 (terminal 3):

```bash
java -cp out client.GameClient
```

Klient może też łączyć się z inną maszyną:

```bash
java -cp out client.GameClient 192.168.0.10
```

Po dołączeniu klient dostaje komunikat `Jesteś: białe` albo `Jesteś: czarne`.
Pierwszy gracz gra białymi, drugi czarnymi. Gdy obaj są podłączeni, serwer wysyła
`START` i aktualny stan planszy.

## Ruch

Format: `A3-B4` (od pola do pola), wielkość liter nie ma znaczenia (`a3-b4` też zadziała).

- kolumny: `A`–`H`
- wiersze: `1`–`8`
- białe poruszają się w stronę większych numerów wierszy (`A3-B4`),
- czarne w stronę mniejszych (`B6-A5`),
- bicie to skok o dwa pola: np. `C3-E5`, jeśli na `D4` stoi pionek przeciwnika.

Błędny ruch nie zmienia planszy i nie zmienia tury — serwer odsyła `ERROR` z powodem.

## Protokół (tekstowy, linie zakończone `\n`)

Klient → serwer:

```
MOVE A3-B4
```

Serwer → klient:

```
COLOR white            # kolor gracza po dołączeniu (white|black)
WAITING                # czekamy na drugiego gracza
START                  # gra się rozpoczęła
STATE white <64 znaki> # czyja tura + zakodowana plansza
ERROR <komunikat>      # np. "To nie Twoja tura."
```

Kodowanie planszy (64 znaki, wiersz 8 → 1, kolumna A → H):

| znak | znaczenie |
|---|---|
| `.` | wolne ciemne pole |
| `-` | jasne pole (niegrywalne) |
| `b` | białe pionki |
| `c` | czarne pionki |
| `B` / `C` | damka biała / czarna |

Litery są spójne z UI: `b` = białe, `c` = czarne.

## Testy

```bash
java -cp out tests.LogicTests
java -cp out tests.LogicUnitTests
java -cp out tests.ServerTests
```

Testy obejmują m.in.: ustawienie początkowe, ruch do przodu, zły kierunek,
cudzy pionek, jasne pole, zajęte pole, bicie, bicie nad pustym/własnym pionkiem.

## Wzorce projektowe

- **Facade** — `GameSession` ukrywa przed klientem szczegóły planszy, walidacji i tury
  (jedno `applyMove(...)`, `getBoard()`, `getTurn()`).
- **Observer** — `GameSession` jest *Subject*, `GameListener` to interfejs obserwatora,
  a `GameRoom` (serwer) jest konkretnym obserwatorem: po każdym udanym ruchu dostaje
  `onStateChanged(board, turn)` i rozgłasza nowy stan do klientów.
- **MVC** — Model-View-Controller, model obejmuje stan gry
  (`Board`, `Field`, `Piece`, `GameSession`) i reguły (`RulesValidator`),
  widok opisuje `GameView` i implementuje `ConsoleView`, a rolę
  kontrolera pełnią `Main` w grze lokalnej i `GameRoom` po stronie serwera.
- **Wydzielona walidacja** — `RulesValidator` skupia reguły w jednym miejscu,
  dzięki czemu ten sam silnik działa lokalnie (`Main`) i na serwerze (`GameRoom`).

Diagramy UML (Mermaid):

- logika: [`diagrams/logicClasses-uml.md`](diagrams/logicClasses-uml.md),
- serwer: [`diagrams/serverClasses-uml.md`](diagrams/serverClasses-uml.md),
- UI: [`diagrams/uiClasses-uml.md`](diagrams/uiClasses-uml.md),
- klient: [`diagrams/clientClasses-uml.md`](diagrams/clientClasses-uml.md),
- tury gry: [`diagrams/gameSessionState-uml.md`](diagrams/gameSessionState-uml.md),
- stan pokoju serwerowego: [`diagrams/gameRoomState-uml.md`](diagrams/gameRoomState-uml.md),
- stan połączenia klienta: [`diagrams/clientState-uml.md`](diagrams/clientState-uml.md),
- logika gry: [`diagrams/logicState-uml.md`](diagrams/logicState-uml.md).

## Uwagi

- Serwer obsługuje jeden pokój (jedną partię) i maksymalnie dwóch graczy.
- Po wyjściu jednego gracza drugi dostaje komunikat „Twój przeciwnik wyszedł…”,
  a nowy gracz dostaje **wolny kolor** (np. po wyjściu białego — białe), a nie drugie czarne.
- Rozłączenie gracza jest wykrywane przez `ClientHandler` (`readLine()` zwraca `null`)
  i gracz jest usuwany z pokoju.
- Ruchy od klientów spoza pokoju (np. trzeciego gracza) są odrzucane komunikatem
  `ERROR Nie jesteś w grze.`.

## Znane ograniczenia (iteracja 1)

- brak resetu planszy po wyjściu obu graczy — nowa para kontynuuje starą partię;
  reset jest planowany w kolejnej iteracji,
- brak wykrywania końca gry (brak pionków / brak legalnych ruchów),
- tylko pionki i pojedyncze bicia — bez damki, wielokrotnych bić i przymusu bicia.

## Autorzy

Projekt zespołowy: [OlciXs/checkers](https://github.com/OlciXs/checkers).
