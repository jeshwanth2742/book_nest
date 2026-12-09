@ECHO OFF
@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script, version 3.2.0
@REM
@REM Required ENV vars:
@REM   JAVA_HOME - location of a JDK home dir
@REM ----------------------------------------------------------------------------

@SETLOCAL
SET BASE_DIR=%~dp0
IF "%BASE_DIR:~-1%"=="\" SET BASE_DIR=%BASE_DIR:~0,-1%

SET WRAPPER_JAR="%BASE_DIR%\.mvn\wrapper\maven-wrapper.jar"
SET WRAPPER_PROPERTIES="%BASE_DIR%\.mvn\wrapper\maven-wrapper.properties"
SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

IF NOT "%JAVA_HOME%"=="" GOTO haveJavaHome
SET JAVACMD=java
GOTO checkJava
:haveJavaHome
SET JAVACMD="%JAVA_HOME%\bin\java.exe"

:checkJava
IF EXIST %WRAPPER_JAR% GOTO runMaven

ECHO Downloading Maven Wrapper...
FOR /F "usebackq tokens=1,* delims==" %%A IN ("%BASE_DIR%\.mvn\wrapper\maven-wrapper.properties") DO (
  IF "%%A"=="wrapperUrl" SET WRAPPER_URL=%%B
)
powershell -Command "Invoke-WebRequest -Uri '%WRAPPER_URL%' -OutFile '%BASE_DIR%\.mvn\wrapper\maven-wrapper.jar'"
IF NOT EXIST %WRAPPER_JAR% (
  ECHO Error: could not download the Maven Wrapper jar automatically.
  ECHO Please install Maven directly instead: https://maven.apache.org/download.cgi
  EXIT /B 1
)

:runMaven
%JAVACMD% -classpath %WRAPPER_JAR% "-Dmaven.multiModuleProjectDirectory=%BASE_DIR%" %WRAPPER_LAUNCHER% %*
@ENDLOCAL
