# Warcaby (checkers) — klient–serwer (iteracje 1–2)

Projekt z Technologii Programowania. Gra w warcaby przez gniazda (sockety),
z **walidacją ruchów po stronie serwera**, **GUI klienta** i przygotowanym
szkieletem **bota serwerowego**.

## Zakres iteracji 1 i 2

- klient i serwer komunikują się przez TCP (socket),
- serwer jest autorytatywny: sprawdza poprawność każdego ruchu i pilnuje tury,
- GUI klienta (AWT/Swing): plansza, podświetlanie legalnych ruchów, ruch myszką
  i obsługa wielokrotnego bicia; widok konsolowy nadal jest dostępny przez `--console`,
- wejście: pojedynczy ruch `A3-B4` albo pełna ścieżka bicia `A3-C5-E7`,
- reguły:
  1. ustawienie początkowe (12 białych, 12 czarnych, puste rzędy 3–4),
  2. naprzemienne tury,
  3. pionki chodzą o jedno pole do przodu (po skosie),
  4. bicie pionkiem — skok o dwa pola przez pionek przeciwnika,
  5. **bicia wielokrotne** — jedna tura, zbite pionki zdejmowane po całej sekwencji,
     bez skakania dwa razy nad tym samym pionkiem,
  6. **przymus bicia** — jeśli bicie jest możliwe, trzeba wykonać sekwencję
     z maksymalną liczbą zbitych pionków,
  7. **promocja na damkę** — tylko po zakończeniu ruchu na ostatnim rzędzie;
     przejście przez linię promocji w trakcie bicia wielokrotnego nie promuje,
  8. **damka** — ruch o dowolną liczbę pól po przekątnej, bicie z odległości,
  9. **koniec gry** — brak pionów / brak legalnego ruchu / poddanie oraz remis
     po 15 kolejnych ruchach damy bez bicia i ruchu pionem albo po 3× tym samym
     układzie planszy — **jeszcze niezaimplementowane**.
- bot po stronie serwera — przygotowany szkielet `BotPlayer`; właściwe losowanie
  legalnego ruchu w `BotPlayer.chooseMove(...)` jest oznaczone jako `TODO`.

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
│   ├── Moves.java            # generator legalnych ruchów i reguły bić
│   ├── MoveParser.java       # parsowanie tekstu na ścieżkę ruchu
│   ├── RulesValidator.java   # używa Moves i wykonuje ruch na planszy
│   ├── GameSession.java      # plansza + tura + Subject (Observer)
│   ├── GameListener.java     # interfejs Observera
│   ├── ErrorType.java        # typy błędów
│   └── GameException.java    # wyjątek z komunikatem
├── ui/
│   ├── GameView.java         # interfejs widoku
│   ├── AwtView.java          # GUI klienta
│   └── ConsoleView.java      # widok konsolowy
├── server/
│   ├── GameServer.java       # nasłuchuje na porcie 5000
│   ├── GameRoom.java         # pokój gry (autorytatywny stan) + Observer
│   ├── ClientHandler.java    # wątek obsługi jednego klienta
│   └── BotPlayer.java        # szkielet bota serwerowego
├── client/
│   └── GameClient.java       # klient GUI lub konsolowy (--console)
├── tests/
│   ├── LogicTests.java       # testy logiki planszy i ruchów
│   ├── LogicUnitTests.java   # testy sesji, planszy i parsera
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

### Wariant 2: klient–serwer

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

Domyślnie klient uruchamia GUI. Widok konsolowy:

```bash
java -cp out client.GameClient --console
```

Klient może też łączyć się z inną maszyną:

```bash
java -cp out client.GameClient 192.168.0.10
```

Po dołączeniu klient dostaje komunikat `Jesteś: białe` albo `Jesteś: czarne`.
Pierwszy gracz gra białymi, drugi czarnymi. Gdy obaj są podłączeni, serwer wysyła
`START` i aktualny stan planszy.

### Wariant 3: tryb bota (szkielet)

Serwer z botem:

```bash
java -cp out server.GameServer --bot
```

Klient:

```bash
java -cp out client.GameClient
```

W tym trybie człowiek gra białymi, a bot czarnymi. Bot nie wykona jednak ruchu,
dopóki `BotPlayer.chooseMove(...)` zwraca `null`; po implementacji tej metody
ruchy bota będą wykonywane automatycznie przez `GameRoom`.

## Ruch

Format: pojedynczy ruch `A3-B4` (od pola do pola) albo pełna ścieżka
wielokrotnego bicia `A3-C5-E7`. Wielkość liter nie ma znaczenia
(`a3-b4` też zadziała).

- kolumny: `A`–`H`
- wiersze: `1`–`8`
- białe poruszają się w stronę większych numerów wierszy (`A3-B4`),
- czarne w stronę mniejszych (`B6-A5`),
- pionki biją we wszystkich czterech kierunkach,
- bicie jest obowiązkowe, a przy kilku możliwościach wybierana jest ścieżka
  z maksymalną liczbą zbitych pionków,
- zbite pionki pozostają na planszy do końca sekwencji i blokują pola,
- damka porusza się po przekątnej o dowolną liczbę wolnych pól i bije z odległości,
- promocja następuje tylko wtedy, gdy ruch kończy się na ostatnim rzędzie.

Błędny ruch nie zmienia planszy i nie zmienia tury — serwer odsyła `ERROR` z powodem.

## Protokół (tekstowy, linie zakończone `\n`)

Klient → serwer:

```
MOVE A3-B4
MOVE A3-C5-E7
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

Obecnie protokół nie ma jeszcze komend poddania ani remisu — jest to część punktu 9.

## Testy

```bash
java -cp out tests.LogicTests
java -cp out tests.LogicUnitTests
java -cp out tests.ServerTests
```

Testy obejmują m.in.: ustawienie początkowe, ruch do przodu, zły kierunek,
cudzy pionek, jasne pole, zajęte pole, bicie, damkę, promocję oraz parsowanie
ścieżek ruchu.

Stan testów po implementacji iteracji 2:

- `LogicUnitTests`: 7/7,
- `ServerTests`: 1/1,
- `LogicTests`: 23/26 — trzy przypadki awansu pochodzą z iteracji 1 i zakładają
  brak przymusu bicia; wymagają aktualizacji do nowych zasad.

## Wzorce projektowe

- **Facade** — `GameSession` ukrywa przed klientem szczegóły planszy, walidacji i tury
  (jedno `applyMove(...)`, `getBoard()`, `getTurn()`).
- **Observer** — `GameSession` jest *Subject*, `GameListener` to interfejs obserwatora,
  a `GameRoom` (serwer) jest konkretnym obserwatorem: po każdym udanym ruchu dostaje
  `onStateChanged(board, turn)` i rozgłasza nowy stan do klientów.
- **MVC** — model obejmuje stan gry (`Board`, `Field`, `Piece`, `GameSession`)
  i reguły (`Moves`, `RulesValidator`), widok opisuje `GameView` i implementują
  `AwtView` oraz `ConsoleView`, a rolę kontrolera pełnią `Main` w grze lokalnej
  i `GameRoom` po stronie serwera.
- **Wspólny silnik reguł** — `Moves` generuje legalne ruchy i zna zasady bić,
  `RulesValidator` korzysta z niego i wykonuje ruch na planszy, dzięki czemu
  ten sam silnik działa lokalnie (`Main`) i na serwerze (`GameRoom`).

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

- Serwer obsługuje jeden pokój (jedną partię) i maksymalnie dwóch graczy;
  w trybie bota jest to jeden człowiek i bot.
- Po wyjściu jednego gracza drugi dostaje komunikat „Twój przeciwnik wyszedł…”,
  a nowy gracz dostaje **wolny kolor** (np. po wyjściu białego — białe), a nie drugie czarne.
- Rozłączenie gracza jest wykrywane przez `ClientHandler` (`readLine()` zwraca `null`)
  i gracz jest usuwany z pokoju.
- Ruchy od klientów spoza pokoju (np. trzeciego gracza) są odrzucane komunikatem
  `ERROR Nie jesteś w grze.`.
- `BotPlayer.chooseMove(...)` jest celowo pozostawiony jako szkielet z `TODO`;
  po jego implementacji `GameRoom` automatycznie wykona ruch bota.

## Znane ograniczenia (stan iteracji 2)

- punkt 9 nie jest jeszcze zaimplementowany: brak wykrywania końca gry,
  poddania, remisów i blokowania dalszych ruchów po zakończeniu partii,
- bot ma przygotowany szkielet, ale nie wybiera jeszcze ruchu,
- brak resetu planszy po wyjściu obu graczy — nowa para kontynuuje starą partię,
- diagramy UML w `diagrams/` częściowo opisują jeszcze iterację 1
  (m.in. starą nazwę `MoveValidator`) i wymagają aktualizacji.

## Autorzy

Projekt zespołowy: [OlciXs/checkers](https://github.com/OlciXs/checkers).
