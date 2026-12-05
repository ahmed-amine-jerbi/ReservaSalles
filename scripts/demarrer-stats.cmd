@echo off
rem Demarre le service Spring Boot (partie B) sur http://localhost:8081
rem Laisser cette fenetre ouverte ; Ctrl+C pour l'arreter.
rem (Pas d'accents dans les fichiers .cmd : cmd.exe les lit mal.)
pushd "%~dp0..\reservasalles-stats"
call .\mvnw.cmd -q spring-boot:run
popd
