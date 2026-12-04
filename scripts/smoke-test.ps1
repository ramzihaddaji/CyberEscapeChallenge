param(
    [string]$ApiUrl = "http://localhost:8080/api"
)

$ErrorActionPreference = "Stop"
$passed = 0
$failed = 0

function Assert-Step {
    param([string]$Name, [bool]$Condition, [string]$Detail = "")
    if ($Condition) {
        Write-Host "[OK]    $Name" -ForegroundColor Green
        $script:passed++
    } else {
        Write-Host "[ECHEC] $Name $Detail" -ForegroundColor Red
        $script:failed++
    }
}

function Invoke-ApiErrorStatus {
    param([scriptblock]$Call)
    try {
        & $Call | Out-Null
        return 200
    } catch {
        $resp = $_.Exception.Response
        if ($null -ne $resp) {
            return [int]$resp.StatusCode
        }
        return -1
    }
}

Write-Host "=== Smoke Test Cyber Escape API ($ApiUrl) ==="

# 0. Health check
$health = Invoke-RestMethod -Uri "$ApiUrl/health" -Method Get
Assert-Step "0. GET /api/health = UP" ($health.status -eq "UP" -and $health.database -eq "UP")

# 1. Start game
$nickname = "SmokeAgent_" + (Get-Random -Minimum 1000 -Maximum 9999)
$startBody = @{ nickname = $nickname } | ConvertTo-Json
$game = Invoke-RestMethod -Uri "$ApiUrl/game/start" -Method Post -ContentType "application/json" -Body $startBody
$sessionId = $game.sessionId
$token = $game.sessionToken
$headers = @{ "X-Session-Token" = $token }
Assert-Step "1. POST /api/game/start -> sessionId + sessionToken" (-not [string]::IsNullOrWhiteSpace($sessionId) -and -not [string]::IsNullOrWhiteSpace($token))

# 2. List puzzles: level 1 UNLOCKED, 2 and 3 LOCKED
$puzzles = Invoke-RestMethod -Uri "$ApiUrl/puzzles?sessionId=$sessionId" -Method Get -Headers $headers
Assert-Step "2. GET /api/puzzles -> niveau 1 UNLOCKED, 2 et 3 LOCKED" (
    $puzzles[0].status -eq "UNLOCKED" -and $puzzles[1].status -eq "LOCKED" -and $puzzles[2].status -eq "LOCKED"
)

# 3. GET /api/puzzles/2 -> 403 tant que niveau 1 non résolu
$statusLocked = Invoke-ApiErrorStatus { Invoke-RestMethod -Uri "$ApiUrl/puzzles/2?sessionId=$sessionId" -Method Get -Headers $headers }
Assert-Step "3. GET /api/puzzles/2 verrouillé -> 403" ($statusLocked -eq 403)

# 4. Mauvaise réponse niveau 1
$p1 = Invoke-RestMethod -Uri "$ApiUrl/puzzles/1?sessionId=$sessionId" -Method Get -Headers $headers
$wrongBody = @{ sessionId = $sessionId; answer = "XSS" } | ConvertTo-Json
$wrong = Invoke-RestMethod -Uri "$ApiUrl/puzzles/$($p1.id)/submit" -Method Post -Headers $headers -ContentType "application/json" -Body $wrongBody
Assert-Step "4. Mauvaise réponse niveau 1 -> correct=false, attemptsUsed=1" (-not $wrong.correct -and $wrong.attemptsUsed -eq 1 -and $wrong.attemptsRemaining -eq 9)

# 5. Bonne réponse niveau 1 -> niveau 2 débloqué
$ok1Body = @{ sessionId = $sessionId; answer = "SQL injection, corrigee avec PreparedStatement" } | ConvertTo-Json
$ok1 = Invoke-RestMethod -Uri "$ApiUrl/puzzles/$($p1.id)/submit" -Method Post -Headers $headers -ContentType "application/json" -Body $ok1Body
Assert-Step "5. Bonne réponse niveau 1 -> niveau 2 débloqué" ($ok1.correct -and $ok1.nextLevelUnlocked)

# 6. Indice sur le niveau en cours -> score -20
$hint = Invoke-RestMethod -Uri "$ApiUrl/game/$sessionId/hint" -Method Post -Headers $headers
Assert-Step "6. POST /api/game/{id}/hint -> pénalité -20 pts" ($hint.penalty -eq 20 -and $hint.score -eq ($ok1.score - 20))

# 7. Niveaux 2..N
$answers = @{
    2 = "LE PIRATE EST DANS LE RESEAU"
    3 = "m.karim"
    4 = "XSS + echappement HTML"
    5 = "cyber-secret-2025"
    6 = "password"
    7 = "verify-account-login.ru"
}

$lastSubmit = $null
for ($lvl = 2; $lvl -le $puzzles.Count; $lvl++) {
    $pz = Invoke-RestMethod -Uri "$ApiUrl/puzzles/$lvl?sessionId=$sessionId" -Method Get -Headers $headers
    $ansBody = @{ sessionId = $sessionId; answer = $answers[$lvl] } | ConvertTo-Json
    $lastSubmit = Invoke-RestMethod -Uri "$ApiUrl/puzzles/$($pz.id)/submit" -Method Post -Headers $headers -ContentType "application/json" -Body $ansBody
    if (-not $lastSubmit.correct) {
        Assert-Step "7. Résolution niveau $lvl" $false "réponse refusée"
    }
}
$expectedScore = ($puzzles.Count * 100) - 20
Assert-Step "7. Tous les niveaux résolus (2..$($puzzles.Count)), score=$expectedScore" ($lastSubmit.gameCompleted -and $lastSubmit.score -eq $expectedScore)

# 8. Result & Leaderboard
$result = Invoke-RestMethod -Uri "$ApiUrl/game/$sessionId/result" -Method Get -Headers $headers
$leaderboard = Invoke-RestMethod -Uri "$ApiUrl/leaderboard?limit=50" -Method Get
$inLb = $null -ne ($leaderboard | Where-Object { $_.nickname -eq $nickname -and $_.score -eq $expectedScore })
Assert-Step "8. Result COMPLETED & présent dans Leaderboard" ($result.status -eq "COMPLETED" -and $result.score -eq $expectedScore -and $inLb)

# 9. Sans X-Session-Token -> 401 ; mauvais jeton -> 401
$noTokenStatus = Invoke-ApiErrorStatus { Invoke-RestMethod -Uri "$ApiUrl/game/$sessionId" -Method Get }
$badTokenStatus = Invoke-ApiErrorStatus { Invoke-RestMethod -Uri "$ApiUrl/game/$sessionId" -Method Get -Headers @{ "X-Session-Token" = "forged-token" } }
Assert-Step "9. Sans token (401) & mauvais token (401)" ($noTokenStatus -eq 401 -and $badTokenStatus -eq 401)

Write-Host "=== Résultat : $passed OK / $failed ÉCHEC ==="
if ($failed -gt 0) { exit 1 }
