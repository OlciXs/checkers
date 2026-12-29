```mermaid
stateDiagram-v2
    [*] --> Rozlaczenie

    Rozlaczenie --> Polaczono: Socket polaczony
    Polaczono --> OczekiwanieNaPrzeciwnika: WAITING
    Polaczono --> Gra: START
    OczekiwanieNaPrzeciwnika --> Gra: START

    Gra --> Gra: STATE / odswierz plansze i tura
    Gra --> Gra: ERROR / wyswietl komunikat
    Gra --> Gra: COLOR / zapamietaj kolor
    Gra --> Gra: MOVE / GUI lub Scanner wysyla MOVE
    Gra --> Wynik: RESULT WIN / LOSS / DRAW
    Gra --> Wynik: poddanie przez przycisk RESIGN

    Wynik --> Rozlaczenie: zamkniecie okna lub EOF
    Gra --> Rozlaczenie: EOF lub blad IO
    Polaczono --> Rozlaczenie: EOF lub blad IO
    OczekiwanieNaPrzeciwnika --> Rozlaczenie: utrata polaczenia
```
