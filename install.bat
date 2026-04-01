@echo off
title Vadose^&Dart Client - Installer
color 0A
echo.
echo  ============================================
echo   Vadose^&Dart Client Installer
echo  ============================================
echo.

:: Check Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo  [!] Java nicht gefunden!
    echo  [!] Bitte Java herunterladen von: https://adoptium.net
    echo.
    start https://adoptium.net/de/temurin/releases/?version=21
    pause
    exit /b 1
)

echo  [+] Java gefunden
echo.

:: Install dir
set INSTALL_DIR=%APPDATA%\VadoseDartClient
mkdir "%INSTALL_DIR%" 2>nul
mkdir "%INSTALL_DIR%\lib" 2>nul

echo  [+] Installiere nach: %INSTALL_DIR%
echo.

:: Copy files
echo  [+] Kopiere Dateien...
xcopy /E /I /Y "%~dp0src" "%INSTALL_DIR%\src" >nul
copy "%~dp0pom.xml" "%INSTALL_DIR%\pom.xml" >nul

:: Check Maven
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo  [+] Maven nicht gefunden - lade herunter...
    powershell -Command "& {Invoke-WebRequest -Uri 'https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip' -OutFile '%INSTALL_DIR%\maven.zip'}"
    powershell -Command "& {Expand-Archive -Path '%INSTALL_DIR%\maven.zip' -DestinationPath '%INSTALL_DIR%'}"
    set MVN=%INSTALL_DIR%\apache-maven-3.9.6\bin\mvn.cmd
) else (
    set MVN=mvn
)

echo  [+] Baue Launcher (Maven)...
cd /d "%INSTALL_DIR%"
%MVN% package -q
if %errorlevel% neq 0 (
    echo  [!] Build fehlgeschlagen!
    pause
    exit /b 1
)

echo  [+] Build erfolgreich!
echo.

:: Create shortcut + launcher script
echo @echo off > "%INSTALL_DIR%\VadoseDart.bat"
echo start javaw -jar "%INSTALL_DIR%\target\VadoseDartClient.jar" >> "%INSTALL_DIR%\VadoseDart.bat"

:: Desktop shortcut via PowerShell
powershell -Command "& { $ws = New-Object -ComObject WScript.Shell; $sc = $ws.CreateShortcut([System.IO.Path]::Combine($env:USERPROFILE, 'Desktop', 'Vadose+Dart Client.lnk')); $sc.TargetPath = '%INSTALL_DIR%\VadoseDart.bat'; $sc.Description = 'Vadose and Dart Minecraft Client'; $sc.Save() }"

echo  ============================================
echo   Installation abgeschlossen!
echo   Desktop-Verknuepfung erstellt.
echo  ============================================
echo.
echo  Starte Launcher...
timeout /t 2 >nul
start javaw -jar "%INSTALL_DIR%\target\VadoseDartClient.jar"
