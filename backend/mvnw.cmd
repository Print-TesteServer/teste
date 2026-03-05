@ECHO OFF
SETLOCAL

SET "BASE_DIR=%~dp0"
REM %~dp0 ends with a trailing backslash; remove it to avoid quoting issues.
IF "%BASE_DIR:~-1%"=="\" SET "BASE_DIR=%BASE_DIR:~0,-1%"

SET "WRAPPER_DIR=%BASE_DIR%\.mvn\wrapper"
SET "WRAPPER_JAR=%WRAPPER_DIR%\maven-wrapper.jar"
SET "WRAPPER_PROPERTIES=%WRAPPER_DIR%\maven-wrapper.properties"

IF NOT EXIST "%WRAPPER_PROPERTIES%" (
  ECHO Missing "%WRAPPER_PROPERTIES%"
  EXIT /B 1
)

IF NOT EXIST "%WRAPPER_JAR%" (
  IF NOT EXIST "%WRAPPER_DIR%" mkdir "%WRAPPER_DIR%"
  ECHO Downloading Maven wrapper jar...
  powershell -NoProfile -ExecutionPolicy Bypass -Command ^
    "$props=Get-Content -LiteralPath '%WRAPPER_PROPERTIES%';" ^
    "$line=($props | Where-Object { $_ -like 'wrapperUrl=*' } | Select-Object -First 1);" ^
    "$u=$line -replace '^wrapperUrl=','';" ^
    "if(-not $u){ throw 'Missing wrapperUrl in properties'; }" ^
    "$p='%WRAPPER_JAR%'; (New-Object Net.WebClient).DownloadFile($u, $p)"
  IF ERRORLEVEL 1 (
    ECHO Failed to download Maven wrapper jar.
    EXIT /B 1
  )
)

java -classpath "%WRAPPER_JAR%" -Dmaven.multiModuleProjectDirectory="%BASE_DIR%" org.apache.maven.wrapper.MavenWrapperMain %*

ENDLOCAL

