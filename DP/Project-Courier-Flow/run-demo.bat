@echo off
echo ==================================================================
echo   Starting CourierFlow 7 Design Patterns Viva CLI Runner
echo ==================================================================
call .\mvnw.cmd compile exec:java -Dmain.class=com.courierflow.PatternDemoMain
