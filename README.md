# VML Puzzle — Prototipo

Este repositorio contiene un prototipo HTML5 de un juego rompecabezas con niveles, pistas e IAP simulada.

Pasos para empaquetar con Capacitor y añadir Google Play Billing (esqueleto):

1) Prerrequisitos

 - Node.js y npm instalados
 - JDK y Android Studio para compilar Android

2) Inicializar Capacitor (si no lo has hecho)

```bash
npm init -y
npm install @capacitor/core @capacitor/cli --save-dev
npx cap init
```

Cuando `npx cap init` te pregunte, usa `com.vml.puzzle` como `appId` y `VML Puzzle` como `appName`.

3) Añadir plataforma Android

```bash
npx cap add android
npx cap sync android
```

4) Instalar plugin de IAP (recomendado: cordova-plugin-purchase)

```bash
# desde la carpeta del proyecto
npm install cordova-plugin-purchase
npx cap sync android
```

5) Integrar el esqueleto

- El archivo `www/js/iap.js` contiene un wrapper simple que expone `window.IAP.buyHints()`.
- En `index.html` el flujo de compra intentará usar `window.IAP.buyHints()` y caerá en modo simulado en navegador.

6) Configurar productos en Google Play Console

 - Crea los productos in-app (managed products/consumables) con el ID `vml.hints.3` (ejemplo).
 - Sube una build de prueba cerrada para verificar compras reales.

Notas y siguientes pasos

 - Para producción, configura correctamente claves de firma de Android y cuentas de Google Play.
 - Sustituye el esqueleto por manejadores de eventos del plugin que verifiquen y validen recibos.
 
Build release AAB y checklist para Play Store

1) Generar la build release (desde Windows / Android Studio):

```bash
# Desde la carpeta del proyecto después de sync
npx cap copy android
npx cap open android
# En Android Studio: Build > Generate Signed Bundle / APK > Android App Bundle
```

O usando Gradle desde línea de comandos:

```bash
cd android
./gradlew bundleRelease
# o en Windows PowerShell
gradlew.bat bundleRelease
```

2) Checklist mínimo para publicar en Play Console:

- Iconos y assets (512x512 store icon, 1024x500 feature graphic).
- Screenshots de la app en resolución real para cada tipo de dispositivo.
- Política de privacidad URL y descripción clara de datos usados (IAP, analytics).
- Lista de productos in-app creados y configurados (IDs coincidentes con la app).
- Firma de la app (keystore) y configuración de releases internos/closed testing para pruebas.

3) Pruebas de compras

- Añade cuentas de prueba en Play Console y sube una versión de prueba.
- Verifica compras consumibles en un dispositivo real usando cuentas de prueba.
- Implementa verificación de recibos en servidor para evitar fraudes en producción.

Si quieres, genero un `build-aab.ps1` con los comandos de Gradle y un checklist más detallado listo para copiar. ¿Lo añado? 

Commitar cambios localmente

He añadido scripts para crear un commit localmente en `scripts/commit.ps1` (PowerShell) y `scripts/commit.sh` (Unix). Ejecuta uno de ellos desde la raíz del proyecto para hacer `git add -A && git commit -m "chore: finalize prototype v1.0"`.

Ejemplo PowerShell:
```powershell
.\scripts\commit.ps1 -Message "chore: finalize prototype v1.0"
```

Ejemplo sh:
```bash
./scripts/commit.sh "chore: finalize prototype v1.0"
```

Commit + Push automático

También añadí scripts que realizan commit y push en un solo paso:

PowerShell:
```powershell
.\scripts\push_and_commit.ps1 -Message "chore: finalize prototype v1.0"
```

Bash:
```bash
./scripts/push_and_commit.sh "chore: finalize prototype v1.0"
```

Los scripts intentan detectar la branch actual y empujan a `origin` por defecto. Revisa permisos y configuración remota antes de usar.