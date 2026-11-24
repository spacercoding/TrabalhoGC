param(
    [string]$BaseUrl = "http://localhost:8080",
    [int]$Users = 20,
    [int]$Duration = 900,
    [double]$Interval = 1
)

Write-Host "Simulando $Users usuarios em $BaseUrl por $Duration segundos..."

$jobs = for ($user = 1; $user -le $Users; $user++) {
    $correlationId = "carga-multi-usuario-$user"

    Start-Job -ArgumentList $BaseUrl, $correlationId, $Duration, $Interval -ScriptBlock {
        param($baseUrl, $correlationId, $durationSeconds, $interval)

        $deadline = (Get-Date).AddSeconds([int]$durationSeconds)

        while ((Get-Date) -lt $deadline) {
            $route = Get-Random -Minimum 0 -Maximum 10

            try {
                if ($route -lt 4) {
                    Invoke-RestMethod -Uri "$baseUrl/saldo" `
                        -Headers @{"X-Correlation-ID"=$correlationId} `
                        -TimeoutSec 5 | Out-Null
                } elseif ($route -lt 7) {
                    Invoke-RestMethod -Uri "$baseUrl/extrato" `
                        -Headers @{"X-Correlation-ID"=$correlationId} `
                        -TimeoutSec 5 -ErrorAction Stop | Out-Null
                } else {
                    Invoke-RestMethod -Method Post -Uri "$baseUrl/pix" `
                        -Headers @{"X-Correlation-ID"=$correlationId; "Content-Type"="application/json"} `
                        -Body '{"valor":25.50}' -TimeoutSec 5 -ErrorAction SilentlyContinue | Out-Null
                }
            } catch {
                # Erros HTTP 500 fazem parte da simulação e não devem parar os usuários.
            }

            Start-Sleep -Seconds $interval
        }
    }
}

# Aguarda todos os processos simulados terminarem.
$jobs | Wait-Job | Receive-Job
$jobs | Remove-Job
Write-Host "Carga finalizada."
