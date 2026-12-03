@echo off
REM Alternatif tanpa VS Code (Windows).
REM Pakai:  set FX=C:\javafx-sdk-27\lib  lalu  run.bat [kelas]   (default: App, atau database.SeedData)
cd /d "%~dp0"
if "%FX%"=="" (echo Set dulu variabel FX, mis. set FX=C:\javafx-sdk-27\lib & exit /b 1)
set MAIN=%1
if "%MAIN%"=="" set MAIN=App
set MODS=javafx.controls,javafx.fxml,javafx.web
if exist out rmdir /s /q out
mkdir out
dir /s /b src\main\java\*.java > sources.txt
javac --module-path "%FX%" --add-modules %MODS% -cp "lib\*" -d out @sources.txt
if errorlevel 1 (del sources.txt & exit /b 1)
del sources.txt
xcopy /e /i /y src\main\resources out > nul
java --module-path "%FX%" --add-modules %MODS% --enable-native-access=javafx.graphics --enable-native-access=javafx.web -cp "out;lib\*" %MAIN%
