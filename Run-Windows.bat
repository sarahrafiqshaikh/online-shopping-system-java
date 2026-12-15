@echo off
cd /d "%~dp0"
where javac >nul 2>&1
if errorlevel 1 (
 echo Install JDK 17 or newer and add its bin folder to PATH.
 pause
 exit /b 1
)
if not exist build mkdir build
javac -encoding UTF-8 --release 17 -d build src\*.java tests\*.java || goto end
copy /Y src\style.css build\ >nul || goto end
java -cp build ShopTest || goto end
java -cp build Main
:end
pause
