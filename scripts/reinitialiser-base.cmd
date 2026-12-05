@echo off
rem Recree toutes les tables et recharge le jeu de demonstration.
rem ATTENTION : efface toutes les donnees de la base reservasalles.
rem (Pas d'accents dans les fichiers .cmd : cmd.exe les lit mal.)
setlocal
set "PSQL=C:\Program Files\PostgreSQL\19\bin\psql.exe"
set "PGPASSWORD=reservasalles"
set "PGCLIENTENCODING=UTF8"
set "DOSSIER=%~dp0..\database"

"%PSQL%" -h localhost -U reservasalles -d reservasalles -v ON_ERROR_STOP=1 -q -f "%DOSSIER%\schema.sql" || goto erreur
"%PSQL%" -h localhost -U reservasalles -d reservasalles -v ON_ERROR_STOP=1 -q -o NUL -f "%DOSSIER%\seed.sql" || goto erreur
echo Base reinitialisee avec le jeu de demonstration.
exit /b 0

:erreur
echo ECHEC de la reinitialisation de la base.
exit /b 1
