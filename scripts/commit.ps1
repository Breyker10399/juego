# Commit script for Windows PowerShell
# Usage: Open PowerShell in the project root and run: .\scripts\commit.ps1 -Message "Tu mensaje"
param(
  [string]$Message = "chore: finalize prototype v1.0"
)

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
  Write-Error "git no está instalado o no está en PATH. Instala Git o ejecuta los comandos manualmente."
  exit 1
}

Write-Host "Staging all changes..."
git add -A

Write-Host "Committing with message: $Message"
git commit -m "$Message"

if ($LASTEXITCODE -eq 0) {
  Write-Host "Commit creado correctamente."
} else {
  Write-Error "Falló el commit. Revisa el estado de git."
}
