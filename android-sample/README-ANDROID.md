Ejemplo de integración nativa Android (Kotlin) para IAP

Archivos de ejemplo en este directorio:
- `PlayBillingHelper.kt` — helper que usa Google Play Billing Library para consultar productos y consumir compras.
- `CapacitorBillingPlugin.kt` — ejemplo de plugin Capacitor que expone `queryProducts` y `buy` al JS.

Pasos para usar en tu app Capacitor:

1) Copia los archivos `.kt` al paquete dentro de `android/app/src/main/java/<tu-paquete>/...`.

2) Añade dependencia de Billing en `android/app/build.gradle`:

```gradle
dependencies {
    implementation 'com.android.billingclient:billing:5.1.0'
}
```

3) Sincroniza Gradle y compila. El plugin Capacitor se registrará si usas la anotación `@CapacitorPlugin`.

4) En la web, llama al plugin nativo desde JavaScript:

```js
// ejemplo para pedir productos
Capacitor.Plugins.BillingPlugin.queryProducts({ products: ['vml.hints.3'] }).then(res => console.log(res));
// ejemplo para iniciar compra
Capacitor.Plugins.BillingPlugin.buy({ productId: 'vml.hints.3' });

// escucha eventos
window.Capacitor.Plugins.BillingPlugin.addListener('purchaseCompleted', ev => { console.log('compra', ev); });

```

Notas importantes:
- Debes verificar recibos en tu servidor antes de otorgar bienes consumibles en producción.
- Para pruebas locales usa cuentas de prueba en Google Play Console y builds firmadas con claves de prueba según la documentación oficial.
