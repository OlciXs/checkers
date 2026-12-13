```mermaid
stateDiagram-v2
    [*] --> Rozlaczenie

    Rozlaczenie --> Polaczono: socket połączony
    Polaczono --> OczekiwanieNaPrzeciwnika: serwer wysyła WAITING
    Polaczono --> Gra: serwer wysyła START

    OczekiwanieNaPrzeciwnika --> Gra: serwer wysyła START
    Gra --> Gra: serwer wysyła STATE
    Gra --> Gra: serwer wysyła komunikat ERROR
    OczekiwanieNaPrzeciwnika --> Rozlaczenie: utrata połączenia
    Gra --> Rozlaczenie: EOF lub błąd IO
    Polaczono --> Rozlaczenie: EOF lub błąd IO
```
