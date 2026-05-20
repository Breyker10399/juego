<#
build-aab.ps1
Script de ayuda para generar un Android App Bundle (AAB) en Windows.

Uso:
  Ejecutar desde la raíz del proyecto (donde está capacitor.config.json)
  .\build-aab.ps1

Requisitos:
 - Java JDK y Android SDK instalados
 - Android Studio/Gradle configurado
#>
Set-StrictMode -Version Latest
Write-Output "Iniciando proceso de build AAB..."

if (-Not (Test-Path android)) {
  Write-Error "Carpeta 'android' no encontrada. Ejecuta 'npx cap add android' primero."
  exit 1
}

Write-Output "Sincronizando y copiando web assets a Android..."
npx cap copy android
npx cap sync android

Write-Output "Ejecutando Gradle para generar bundleRelease..."
Push-Location android
try {
  if (Test-Path gradlew.bat) {
    & .\gradlew.bat bundleRelease
  } else {
    & gradle wrapper
    & .\gradlew.bat bundleRelease
  }
  Write-Output "Bundle generado: android/app/build/outputs/bundle/release/app-release.aab"
} catch {
  Write-Error "Error en build: $_"
  exit 1
} finally {
  Pop-Location
}

Write-Output "Build completado. Revisa android/app/build/outputs/bundle/release/"
Write-Output "Recuerda firmar y configurar en Play Console antes de publicar."
