# Push and commit script for Windows PowerShell
# Usage: .\scripts\push_and_commit.ps1 -Message "Your commit message" [-Remote "origin"]
param(
  [string]$Message = "chore: finalize prototype v1.0",
  [string]$Remote = "origin",
  [string]$Branch = ''
)

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
  Write-Error "git no está instalado o no está en PATH. Instala Git o ejecuta los comandos manualmente."
  exit 1
}

if ([string]::IsNullOrWhiteSpace($Branch)){
  $Branch = (git rev-parse --abbrev-ref HEAD).Trim()
}

Write-Host "Staging all changes..."
git add -A

Write-Host "Committing with message: $Message"
$commitResult = git commit -m "$Message" 2>&1
if ($LASTEXITCODE -ne 0){
  Write-Warning "Commit returned non-zero. Message from git:"
  Write-Host $commitResult
  Write-Warning "Continuing to push (may be nothing to push)."
}

Write-Host "Pushing to $Remote/$Branch ..."
git push $Remote $Branch

if ($LASTEXITCODE -eq 0) {
  Write-Host "Push completed successfully."
} else {
  Write-Error "Push failed. Revisa el estado de git y permisos para push."
}
