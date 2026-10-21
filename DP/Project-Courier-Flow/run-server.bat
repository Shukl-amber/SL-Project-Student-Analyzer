@echo off
echo ==================================================================
echo   Starting CourierFlow REST Backend Server
echo ==================================================================
call .\mvnw.cmd compile exec:java
