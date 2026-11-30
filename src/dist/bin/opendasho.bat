@echo off
setlocal
set APP_HOME=%~dp0..
if defined JAVA_HOME (
  set JAVA=%JAVA_HOME%\bin\java.exe
) else (
  set JAVA=java
)
"%JAVA%" %OPEN_DASHO_OPTS% -cp "%APP_HOME%\lib\*" com.preemptive.dasho.launcher.DashOPro %*
exit /b %ERRORLEVEL%
