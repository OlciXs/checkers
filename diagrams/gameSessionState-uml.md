```mermaid
stateDiagram-v2
    [*] --> ONGOING

    ONGOING --> ONGOING: poprawny ruch / zmiana tury i powiadomienie
    ONGOING --> ONGOING: bledny ruch / plansza i tura bez zmian
    ONGOING --> FINISHED: brak pionow gracza / brak legalnego ruchu
    ONGOING --> DRAW: 15 kolejnych ruchow dam bez bicia i ruchu pionem
    ONGOING --> DRAW: ten sam układ planszy i tura wystapil 3 razy
    ONGOING --> FINISHED: endGame(false) / poddanie
    ONGOING --> DRAW: endGame(true)

    FINISHED --> [*]
    DRAW --> [*]

    state ONGOING {
        [*] --> TuraBialych
        TuraBialych --> WalidacjaBialych: applyMove(path)
        TuraCzarnych --> WalidacjaCzarnych: applyMove(path)

        WalidacjaBialych --> TuraCzarnych: ruch legalny
        WalidacjaBialych --> TuraBialych: GameException
        WalidacjaCzarnych --> TuraBialych: ruch legalny
        WalidacjaCzarnych --> TuraCzarnych: GameException

        state WalidacjaBialych {
            [*] --> ParserSciezki
            ParserSciezki --> LegalMoves: MoveParser i Moves
            LegalMoves --> KoniecRuchu: zwykly ruch lub sekwencja bicia
            KoniecRuchu --> [*]: RulesValidator zmienia plansze
        }

        state WalidacjaCzarnych {
            [*] --> ParserSciezkiC
            ParserSciezkiC --> LegalMovesC: MoveParser i Moves
            LegalMovesC --> KoniecRuchuC: zwykly ruch lub sekwencja bicia
            KoniecRuchuC --> [*]: RulesValidator zmienia plansze
        }
    }
```
