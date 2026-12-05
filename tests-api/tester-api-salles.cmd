@echo off
rem =====================================================================
rem Requetes de test de l'API REST /api/salles (partie A), avec curl.
rem Prerequis : Tomcat demarre et l'application deployee.
rem L'API est reservee aux administrateurs : on se connecte d'abord
rem par /login et curl garde le cookie de session dans cookies.txt.
rem (Pas d'accents dans ce fichier : cmd.exe les lit mal.)
rem Avec Docker : tester-api-salles.cmd 9080
rem =====================================================================
setlocal
set "PORT=8080"
if not "%~1"=="" set "PORT=%~1"
set "API=http://localhost:%PORT%/reservasalles"
set "COOKIES=%TEMP%\reservasalles-cookies.txt"
set "CODE=-s -w "\n[HTTP %%{http_code}]\n\n""

echo === 1. Sans connexion : attendu 401
curl %CODE% "%API%/api/salles"

echo === 2. Connexion en administrateur : attendu 302 (redirection vers l'accueil)
curl -s -o NUL -w "HTTP %%{http_code}\n\n" -c "%COOKIES%" -d "email=admin@esen.tn&motDePasse=admin123" "%API%/login"

echo === 3. GET liste des salles : attendu 200
curl %CODE% -b "%COOKIES%" "%API%/api/salles"

echo === 4. GET une salle : attendu 200
curl %CODE% -b "%COOKIES%" "%API%/api/salles/1"

echo === 5. GET salle inexistante : attendu 404
curl %CODE% -b "%COOKIES%" "%API%/api/salles/9999"

echo === 6. POST creation : attendu 201 + en-tete Location
for /f "delims=" %%L in ('curl -s -o NUL -w "%%header{location}" -b "%COOKIES%" -H "Content-Type: application/json" -d "{\"nom\":\"Salle API\",\"batiment\":\"Batiment D\",\"capacite\":18,\"description\":\"Creee par curl\"}" "%API%/api/salles"') do set "LOCATION=%%L"
echo Location : %LOCATION%
rem Le dernier morceau de l'adresse est l'identifiant de la nouvelle salle.
for %%A in (%LOCATION:/= %) do set "ID=%%A"
echo Nouvelle salle : id %ID%
echo.

echo === 7. POST donnees invalides (capacite 0) : attendu 400
curl %CODE% -b "%COOKIES%" -H "Content-Type: application/json" -d "{\"nom\":\"Salle vide\",\"batiment\":\"D\",\"capacite\":0}" "%API%/api/salles"

echo === 8. POST nom deja pris : attendu 400
curl %CODE% -b "%COOKIES%" -H "Content-Type: application/json" -d "{\"nom\":\"Amphi A\",\"batiment\":\"A\",\"capacite\":50}" "%API%/api/salles"

echo === 9. PUT modification : attendu 200
curl %CODE% -b "%COOKIES%" -X PUT -H "Content-Type: application/json" -d "{\"nom\":\"Salle API\",\"batiment\":\"Batiment D\",\"capacite\":25,\"description\":\"Modifiee par curl\"}" "%API%/api/salles/%ID%"

echo === 10. PUT salle inexistante : attendu 404
curl %CODE% -b "%COOKIES%" -X PUT -H "Content-Type: application/json" -d "{\"nom\":\"X\",\"batiment\":\"X\",\"capacite\":5}" "%API%/api/salles/9999"

echo === 11. DELETE salle qui a des reservations : attendu 409
curl %CODE% -b "%COOKIES%" -X DELETE "%API%/api/salles/1"

echo === 12. DELETE salle creee : attendu 204
curl %CODE% -b "%COOKIES%" -X DELETE "%API%/api/salles/%ID%"

echo === 13. DELETE a nouveau : attendu 404
curl %CODE% -b "%COOKIES%" -X DELETE "%API%/api/salles/%ID%"

echo === 14. Utilisateur simple : attendu 403
curl -s -o NUL -c "%COOKIES%.user" -d "email=user1@esen.tn&motDePasse=user1234" "%API%/login"
curl %CODE% -b "%COOKIES%.user" "%API%/api/salles"

del "%COOKIES%" "%COOKIES%.user" 2>NUL
endlocal
