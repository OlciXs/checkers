```mermaid
stateDiagram-v2
    [*] --> TuraBialych

    TuraBialych --> TuraCzarnych: poprawny ruch białych
    TuraBialych --> TuraBialych: niepoprawny ruch / przesłano ruch czarnych

    TuraCzarnych --> TuraBialych: poprawny ruch czarnych
    TuraCzarnych --> TuraCzarnych: niepoprawny ruch / przesłano ruch białych
```
