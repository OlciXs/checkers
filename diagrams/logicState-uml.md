```mermaid
stateDiagram-v2
    [*] --> PlanszaZainicjalizowana

    PlanszaZainicjalizowana --> CzekanieNaRuchBialych: utworzenie GameSession

    CzekanieNaRuchBialych --> WalidacjaRuchuBialych: applyMove(path)
    WalidacjaRuchuBialych --> CzekanieNaRuchCzarnych: ruch legalny
    WalidacjaRuchuBialych --> CzekanieNaRuchBialych: GameException

    CzekanieNaRuchCzarnych --> WalidacjaRuchuCzarnych: applyMove(path)
    WalidacjaRuchuCzarnych --> CzekanieNaRuchBialych: ruch legalny
    WalidacjaRuchuCzarnych --> CzekanieNaRuchCzarnych: GameException

    CzekanieNaRuchBialych --> KoniecPartii: brak pionow / brak ruchu / poddanie / remis
    CzekanieNaRuchCzarnych --> KoniecPartii: brak pionow / brak ruchu / poddanie / remis
    KoniecPartii --> [*]

    state WalidacjaRuchuBialych {
        [*] --> Moves.validatePath
        Moves.validatePath --> RuchZwykly: jedna prosta sciezka
        Moves.validatePath --> BicieWielokrotne: sekwencja bicia
        Moves.validatePath --> [*]: NO_PIECE / NOT_YOUR_PIECE / LIGHT_SQUARE
        Moves.validatePath --> [*]: TARGET_OCCUPIED / WRONG_DIRECTION / ILLEGAL_MOVE
        RuchZwykly --> ZmianaPlanszy: pionek lub damka
        BicieWielokrotne --> ZmianaPlanszy: brak ponownych skokow i obowiązkowa maksymalna sekwencja
        ZmianaPlanszy --> Promocja: koniec ruchu pionka na rzedzie 0 lub 7
        ZmianaPlanszy --> [*]: bez promocji
        Promocja --> [*]: pionek staje sie damka
    }

    state WalidacjaRuchuCzarnych {
        [*] --> Moves.validatePath
        Moves.validatePath --> RuchZwyklyC: jedna prosta sciezka
        Moves.validatePath --> BicieWielokrotneC: sekwencja bicia
        Moves.validatePath --> [*]: GameException
        RuchZwyklyC --> ZmianaPlanszyC
        BicieWielokrotneC --> ZmianaPlanszyC
        ZmianaPlanszyC --> PromocjaC: koniec ruchu na rzedzie promocji
        ZmianaPlanszyC --> [*]: bez promocji
        PromocjaC --> [*]: pionek staje sie damka
    }
```
