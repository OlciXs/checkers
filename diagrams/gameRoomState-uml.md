```mermaid
stateDiagram-v2
    [*] --> BrakGraczy

    BrakGraczy --> OczekiwanieNaDrugiego: pierwszy gracz dolacza bez bota
    BrakGraczy --> GraTrwaZBotem: join() z BotPlayer
    OczekiwanieNaDrugiego --> GraTrwa: drugi gracz dolacza

    GraTrwa --> GraTrwa: poprawny MOVE / STATE
    GraTrwa --> GraTrwa: bledny MOVE / ERROR
    GraTrwa --> GraTrwa: ruch blednej tury / ERROR
    GraTrwa --> Wynik: poddanie, brak ruchu, brak pionow lub remis
    GraTrwa --> OczekiwanieNaZastepce: jeden gracz opuszcza pokoj

    OczekiwanieNaZastepce --> GraTrwa: nowy gracz dostaje wolny kolor i dolacza
    OczekiwanieNaZastepce --> BrakGraczy: ostatni gracz opuszcza pokoj

    GraTrwaZBotem --> GraTrwaZBotem: ruch czlowieka / STATE
    GraTrwaZBotem --> GraTrwaZBotem: bledny ruch / ERROR
    GraTrwaZBotem --> GraTrwaZBotem: bot wykonuje ruch po swoim kolejnym stanie
    GraTrwaZBotem --> Wynik: poddanie, brak ruchu, brak pionow lub remis
    GraTrwaZBotem --> BrakGraczy: czlowiek opuszcza pokoj

    Wynik --> BrakGraczy: wszyscy gracze opuszczaja pokoj
    Wynik --> Wynik: dalszy MOVE odrzucony / GAME_OVER
```
