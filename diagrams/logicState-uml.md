```mermaid
stateDiagram-v2
    [*] --> PlanszaZainicjalizowana

    PlanszaZainicjalizowana --> CzekanieNaRuchBialych: utworzenie GameSession

    CzekanieNaRuchBialych --> WalidacjaRuchuBialych: applyMove(...) od białych
    WalidacjaRuchuBialych --> CzekanieNaRuchCzarnych: ruch zwykły lub bicie poprawne
    WalidacjaRuchuBialych --> CzekanieNaRuchBialych: GameException / ruch odrzucony

    CzekanieNaRuchCzarnych --> WalidacjaRuchuCzarnych: applyMove(...) od czarnych
    WalidacjaRuchuCzarnych --> CzekanieNaRuchBialych: ruch zwykły lub bicie poprawne
    WalidacjaRuchuCzarnych --> CzekanieNaRuchCzarnych: GameException / ruch odrzucony

    state WalidacjaRuchuBialych {
        [*] --> SprawdzenieFormatU
        SprawdzenieFormatU --> SprawdzeniePionka: MoveValidator zwrócił współrzędne
        SprawdzenieFormatU --> [*]: INVALID_FORMAT

        SprawdzeniePionka --> SprawdzenieCel: poprawny własny pionek
        SprawdzeniePionka --> [*]: NO_PIECE / NOT_YOUR_PIECE

        SprawdzenieCel --> ZmianaPlanszy: cel wolny i ruch zgodny
        SprawdzenieCel --> [*]: LIGHT_SQUARE / TARGET_OCCUPIED
        SprawdzenieCel --> [*]: WRONG_DIRECTION / ILLEGAL_MOVE / NOTHING_TO_CAPTURE

        ZmianaPlanszy --> PowiadomienieListenerow
        PowiadomienieListenerow --> [*]: onStateChanged(...)
    }

    state WalidacjaRuchuCzarnych {
        [*] --> SprawdzenieFormatC
        SprawdzenieFormatC --> SprawdzeniePionkaC: MoveValidator zwrócił współrzędne
        SprawdzenieFormatC --> [*]: INVALID_FORMAT

        SprawdzeniePionkaC --> SprawdzenieCelC: poprawny własny pionek
        SprawdzeniePionkaC --> [*]: NO_PIECE / NOT_YOUR_PIECE

        SprawdzenieCelC --> ZmianaPlanszyC: cel wolny i ruch zgodny
        SprawdzenieCelC --> [*]: LIGHT_SQUARE / TARGET_OCCUPIED
        SprawdzenieCelC --> [*]: WRONG_DIRECTION / ILLEGAL_MOVE / NOTHING_TO_CAPTURE

        ZmianaPlanszyC --> PowiadomienieListenerowC
        PowiadomienieListenerowC --> [*]: onStateChanged(...)
    }
```
