@echo off
setlocal

:: JavaFX ve JAR yolları
set JAVAFX_PATH=C:\javafx-sdk-24.0.1\lib
set SQLITE_JDBC_PATH=lib\sqlite-jdbc-3.49.1.0.jar
set ITEXT_JAR=lib\itext-2.1.7.jar
set OUT_DIR=out

:: Derleniyor
echo Derleniyor...
if not exist %OUT_DIR% mkdir %OUT_DIR%

javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml ^
-cp "%SQLITE_JDBC_PATH%;%ITEXT_JAR%" -d %OUT_DIR% ^
src\app\*.java src\ui\*.java src\db\*.java src\model\*.java src\util\*.java

if %ERRORLEVEL% NEQ 0 (
    echo Derleme hatası oluştu!
    pause
    exit /b
)

:: Çalıştırılıyor
echo Çalıştırılıyor...
java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml ^
-cp "%OUT_DIR%;%SQLITE_JDBC_PATH%;%ITEXT_JAR%" app.Main

pause
