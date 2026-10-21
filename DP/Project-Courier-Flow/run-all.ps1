Set-Location -Path $PSScriptRoot

Write-Host "==================================================================" -ForegroundColor Cyan
Write-Host "   Starting CourierFlow Full Application (Backend + Frontend)" -ForegroundColor Cyan
Write-Host "==================================================================" -ForegroundColor Cyan

Write-Host "[1/3] Starting Backend Server on http://localhost:8080 ..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k", "call .\mvnw.cmd compile exec:java" -WorkingDirectory $PSScriptRoot

Write-Host "[2/3] Starting Frontend Dev Server on http://localhost:5173 ..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k", "npm run dev" -WorkingDirectory "$PSScriptRoot\frontend"

Start-Sleep -Seconds 3
Write-Host "[3/3] Opening browser at http://localhost:5173 ..." -ForegroundColor Green
Start-Process "http://localhost:5173"

Write-Host "==================================================================" -ForegroundColor Green
Write-Host "CourierFlow is running!" -ForegroundColor Green
Write-Host "  Frontend: http://localhost:5173" -ForegroundColor White
Write-Host "  Backend:  http://localhost:8080/api" -ForegroundColor White
Write-Host "  Demo Accounts:" -ForegroundColor White
Write-Host "    Customer: rahul@example.com / password123" -ForegroundColor Gray
Write-Host "    Admin:    admin@courierflow.com / admin123" -ForegroundColor Gray
Write-Host "==================================================================" -ForegroundColor Green
