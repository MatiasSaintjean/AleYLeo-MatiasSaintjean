# Ale y Leo Android

App Android con Kotlin, Compose, Material 3, MVVM, Room, Retrofit y Google Code Scanner. Catálogo, cuentas, pedidos y administración usan la API. Favoritos y carrito se conservan en Room por cuenta.

## Laboratorio

1. Abre esta carpeta en Android Studio. Usa JDK 21 para Gradle e instala Android SDK Platform 36 y Build-Tools 36.0.0.
2. Arranca el backend en el mismo PC. Verifica que http://127.0.0.1:8080/api/productos responde.
3. Con el emulador en marcha o el teléfono conectado por USB con depuración habilitada, ejecuta `adb reverse tcp:8080 tcp:8080`. Si hay varios dispositivos, agrega `-s SERIAL` a ADB. Repite el comando al reconectar el dispositivo.
4. Ejecuta `app` desde Android Studio. Para un servidor accesible por red, configura `aleyleo.apiUrl=https://servidor/api/` en el Gradle del entorno o pásalo con `-P`. La URL debe terminar en `/`. El valor por defecto usa el túnel de ADB.

Cuentas ficticias de laboratorio:

- Cliente: `cliente@aleyleo.test` / `Cliente123!`
- Administración: `admin@aleyleo.test` / `Admin123!`

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

El lector acepta códigos como `ALELEO:1`, donde 1 es el identificador remoto del producto. Necesita Google Play Services y puede requerir Internet la primera vez. Si el servidor rechaza el JWT, vuelve a iniciar sesión. Los favoritos y el carrito reaparecen al entrar con la misma cuenta.

## APK Release

Crea o reutiliza un almacén de firma privado fuera de las carpetas del proyecto. Para una instalación nueva puedes generar uno con `keytool -genkeypair -keystore RUTA_PRIVADA.p12 -storetype PKCS12 -alias aley-leo -keyalg RSA -keysize 2048 -validity 10000`. Conserva el archivo y las claves para futuras actualizaciones.

En una consola privada configura las variables de entorno `ALEYLEO_KEYSTORE` (ruta absoluta), `ALEYLEO_STORE_PASSWORD`, `ALEYLEO_KEY_ALIAS` y `ALEYLEO_KEY_PASSWORD`. Luego ejecuta:

```powershell
.\gradlew.bat testDebugUnitTest assembleRelease
apksigner verify --verbose --print-certs app\build\outputs\apk\release\app-release.apk
```

Usa el `apksigner.bat` de Build-Tools 36.0.0 si el comando no está en PATH. Instala y prueba el APK firmado con el destino de API que usará el evaluador. Con el destino de laboratorio, el backend debe estar iniciado y el dispositivo debe tener activo el túnel de ADB.
