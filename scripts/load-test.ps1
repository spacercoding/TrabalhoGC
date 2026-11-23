param(
    [string]$BaseUrl = "http://localhost:8080",
    [int]$Duration = 60,
    [double]$Interval = 0.5
)

$deadline = (Get-Date).AddSeconds($Duration)
Write-Host "Chamando $BaseUrl por $Duration segundos..."

while ((Get-Date) -lt $deadline) {
    try {
        Invoke-RestMethod -Uri "$BaseUrl/saldo" -Headers @{"X-Correlation-ID"="carga-powershell"} | Out-Null
        Invoke-RestMethod -Uri "$BaseUrl/extrato" -Headers @{"X-Correlation-ID"="carga-powershell"} -ErrorAction Stop | Out-Null
        Invoke-RestMethod -Method Post -Uri "$BaseUrl/pix" `
            -Headers @{"X-Correlation-ID"="carga-powershell"; "Content-Type"="application/json"} `
            -Body '{"valor":25.50}' -ErrorAction SilentlyContinue | Out-Null
    } catch {
        # HTTP 500 também faz parte da simulação e não interrompe o gerador.
    }
    Start-Sleep -Seconds $Interval
}
