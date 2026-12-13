```mermaid
stateDiagram-v2
    [*] --> BrakGraczy

    BrakGraczy --> OczekiwanieNaDrugiego: pierwszy gracz dołącza
    OczekiwanieNaDrugiego --> GraTrwa: drugi gracz dołącza

    GraTrwa --> GraTrwa: poprawny ruch / rozgłoszenie STATE
    GraTrwa --> GraTrwa: błąd ruchu / komunikat ERROR
    GraTrwa --> OczekiwanieNaZastepce: jeden gracz opuszcza pokój

    OczekiwanieNaZastepce --> GraTrwa: nowy gracz dołącza
    OczekiwanieNaZastepce --> BrakGraczy: ostatni gracz opuszcza pokój

    GraTrwa --> GraTrwa: trzeci gracz / pokój jest pełny
```
