Start-Process -FilePath '.\\mvnw' -ArgumentList 'spring-boot:run' -WorkingDirectory 'C:\\Users\\hp\\Downloads\\FoodRescue\\FoodRescue' -NoNewWindow
Start-Sleep -Seconds 2
$uri = 'http://localhost:8081'
$ok = $false
for ($i = 0; $i -lt 60 -and -not $ok; $i++) {
    try {
        Invoke-WebRequest -Uri $uri -UseBasicParsing -TimeoutSec 2 | Out-Null
        $ok = $true
        break
    } catch {
        Start-Sleep -Seconds 1
    }
}
if (-not $ok) {
    Write-Output 'ERROR: server did not become ready within timeout'
    exit 2
}
$content = (Invoke-WebRequest -Uri $uri -UseBasicParsing).Content
Set-Content -Path .\target\landing_page.html -Value $content -Encoding utf8
Get-Content .\target\landing_page.html -TotalCount 200
