@echo off
rem Construit l'application web (partie A) et la copie dans Tomcat.
rem Tomcat la redeploie tout seul : http://localhost:8080/reservasalles/
rem (Pas d'accents dans les fichiers .cmd : cmd.exe les lit mal.)
setlocal
set "TOMCAT=C:\tomcat10"
pushd "%~dp0..\reservasalles-web"
call .\mvnw.cmd -q -B package -DskipTests || goto erreur
copy /Y "target\reservasalles.war" "%TOMCAT%\webapps\reservasalles.war" >nul || goto erreur
popd
echo WAR copie dans %TOMCAT%\webapps. Ouvrez http://localhost:8080/reservasalles/
exit /b 0

:erreur
popd
echo ECHEC de la construction ou de la copie.
exit /b 1
