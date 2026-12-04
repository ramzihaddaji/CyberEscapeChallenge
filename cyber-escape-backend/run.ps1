$ErrorActionPreference = "Stop"

$envFile = Join-Path $PSScriptRoot ".env"
if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object {
        $line = $_.Trim()
        if ($line -and -not $line.StartsWith("#")) {
            $idx = $line.IndexOf("=")
            if ($idx -gt 0) {
                $name = $line.Substring(0, $idx).Trim()
                $val = $line.Substring($idx + 1).Trim()
                [Environment]::SetEnvironmentVariable($name, $val, "Process")
            }
        }
    }
    Write-Host "Variables chargées depuis .env"
} else {
    Write-Host "Aucun .env trouvé, utilisation du profil par défaut (dev)."
}

mvn -f (Join-Path $PSScriptRoot "pom.xml") spring-boot:run
