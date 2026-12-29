@echo off
cd /d "%~dp0"
if not exist target\classes\ma\immobilier\rmi\StatistiquesServeur.class call mvn package
if errorlevel 1 exit /b 1
set "CP=target\classes;target\gestion-immobilier\WEB-INF\lib\*"
start "Serveur RMI ImmoGestion" /b java -cp "%CP%" ma.immobilier.rmi.RmiServer
java -cp "%CP%" ma.immobilier.rmi.StatistiquesClient
if errorlevel 1 pause
