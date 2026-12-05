@echo off
cd /d "%~dp0"

if not exist out mkdir out

echo Compiling...
javac --release 17 -encoding UTF-8 -d out shop\Main.java shop\cli\*.java shop\model\*.java shop\service\*.java shop\gui\*.java shop\gui\panel\*.java
if errorlevel 1 (
  echo Compile failed.
  pause
  exit /b 1
)

echo Starting shop GUI...
start "" javaw -cp out shop.gui.ShopGuiMain
