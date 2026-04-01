# Vadose & Dart Client — Download

## Schnellinstallation

### Windows (PowerShell, einzeilig)
```powershell
irm https://github.com/DEIN_GITHUB/VadoseDartClient/releases/latest/download/VadoseDartClient.jar -OutFile "$env:APPDATA\VadoseDartClient.jar"; Start-Process javaw -ArgumentList '-jar', "$env:APPDATA\VadoseDartClient.jar"
```

### Linux/macOS
```bash
curl -L https://github.com/DEIN_GITHUB/VadoseDartClient/releases/latest/download/VadoseDartClient.jar -o ~/VadoseDartClient.jar && java -jar ~/VadoseDartClient.jar
```

## Manuell
1. [VadoseDartClient.jar herunterladen](https://github.com/DEIN_GITHUB/VadoseDartClient/releases/latest)
2. Doppelklick auf die `.jar`
3. Fertig!

## Voraussetzung
- [Java 17+](https://adoptium.net/de/temurin/releases/?version=21) — einmal installieren, dann läuft alles.
