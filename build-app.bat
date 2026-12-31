@echo off
setlocal
cd /d "%~dp0"

rem ===== CHANGE THIS to the JavaFX "jmods" folder you unzipped =====
set "FX_JMODS=C:\Users\Conor\Downloads\openjfx-21.0.13.1_windows-x64_bin-jmods\javafx-jmods-21.0.13.1"

if not exist "%FX_JMODS%\javafx.controls.jmod" (
    echo Could not find javafx.controls.jmod in "%FX_JMODS%".
    echo Edit the FX_JMODS line at the top of this file.
    goto :fail
)

rem ----- Find the full Java install, since jpackage usually isn't on the PATH -----
set "JDK="
for /f "tokens=1* delims==" %%A in ('java -XshowSettings:properties -version 2^>^&1 ^| findstr /c:"java.home"') do set "JDK=%%B"
if not defined JDK (
    echo Java was not found. Install JDK 17 or newer.
    goto :fail
)
set "JDK=%JDK:~1%"
if not exist "%JDK%\bin\jpackage.exe" (
    echo jpackage.exe is not in "%JDK%\bin".
    echo That Java install is not a full JDK. Install JDK 17 or newer.
    goto :fail
)
set "PATH=%JDK%\bin;%PATH%"
echo Using Java from "%JDK%"

if exist build rmdir /s /q build
if exist dist rmdir /s /q dist

rem ----- Find the project files, in this folder or any folder inside it -----
set "SRC="
set "CSS="
set "IMG="
for /r %%F in (HomeScreen.java) do if exist "%%F" set "SRC=%%~dpF"
for /r %%F in (styles.css) do if exist "%%F" set "CSS=%%F"
for /r %%F in (rain.gif) do if exist "%%F" set "IMG=%%~dpF"
if defined SRC if exist "%SRC%styles.css" set "CSS=%SRC%styles.css"
if defined SRC if exist "%SRC%images\rain.gif" set "IMG=%SRC%images\"

if not defined SRC (
    echo Could not find HomeScreen.java in "%~dp0" or any folder inside it.
    echo Move this script into your project folder and run it again.
    goto :fail
)
if not defined CSS (
    echo Could not find styles.css in your project folder.
    goto :fail
)
if not defined IMG (
    echo Could not find rain.gif in your project folder.
    goto :fail
)
echo Code:   "%SRC%"
echo Styles: "%CSS%"
echo Images: "%IMG%"

mkdir build\classes\images
mkdir build\jar

echo Compiling...
pushd "%SRC%"
javac -encoding UTF-8 --module-path "%FX_JMODS%" --add-modules javafx.controls -d "%~dp0build\classes" *.java
set "RESULT=%ERRORLEVEL%"
popd
if not "%RESULT%"=="0" goto :fail
copy /y "%CSS%" build\classes\ >nul
copy /y "%IMG%*" build\classes\images\ >nul

echo Making the jar...
jar --create --file build\jar\matrix-quiz.jar --main-class HomeScreen -C build\classes . || goto :fail

echo Making the app. This can take a minute...
jpackage --type app-image --name "Matrix Quiz" --dest dist ^
    --input build\jar --main-jar matrix-quiz.jar --main-class HomeScreen ^
    --module-path "%FX_JMODS%" --add-modules javafx.controls || goto :fail

echo Zipping it...
powershell -NoProfile -Command "Compress-Archive -Path 'dist\Matrix Quiz' -DestinationPath 'dist\Matrix-Quiz-Windows.zip' -Force" || goto :fail

echo.
echo Done! Share this file: dist\Matrix-Quiz-Windows.zip
pause
exit /b 0

:fail
echo.
echo The app was not built. See the message above.
pause
exit /b 1
