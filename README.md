# Nudora · Aplicación Android

Aplicación de **Nudora** para registrar ingresos y gastos personales, desarrollada como Trabajo de Fin de Grado del ciclo de Desarrollo de Aplicaciones Multiplataforma (Digitech, curso 2026/2027).

Se puede usar de dos formas:

- **Con cuenta:** los datos se guardan en el servidor, que está en **[Nudora-Backend](https://github.com/BryanSteve67/Nudora-Backend)**.
- **Como invitado:** los datos se guardan solo en el teléfono y no hace falta servidor.

| Tecnología | Versión |
|---|---|
| Kotlin | 2.2.10 |
| Jetpack Compose (BOM) | 2024.09.00 |
| Android | desde 8.0 (API 26) |

## Requisitos

- Android Studio (se usó Panda 2, 2025.3.2), que incluye el SDK de Android y `adb`.
- Para usar la app con cuenta: el servidor en marcha, según el [README de Nudora-Backend](https://github.com/BryanSteve67/Nudora-Backend#3-arranque). Para el modo invitado no hace falta.

## 1. Abrir el proyecto

Abrir la carpeta del proyecto en Android Studio y esperar a que Gradle termine de sincronizar.

## 2. Emulador

1. Crear un dispositivo virtual en el *Device Manager* (se probó con un Pixel 9 Pro, API 36.1).
2. Ejecutar la app con *Run*.

No hay que configurar nada: por defecto la app se conecta a `http://10.0.2.2:8081/`, que es la dirección con la que el emulador ve al ordenador. Dentro del emulador, `localhost` es el propio emulador, no el ordenador.

## 3. Teléfono real

El teléfono no puede usar `10.0.2.2`. Se conecta por **depuración inalámbrica** y con `adb reverse`, que redirige el puerto 8081 del teléfono al del ordenador. Así la app usa `localhost:8081` sin depender de la IP del ordenador ni del cortafuegos. El teléfono y el ordenador deben estar en la misma red Wi-Fi, y el servidor arrancado ([Nudora-Backend](https://github.com/BryanSteve67/Nudora-Backend#3-arranque)).

1. En el teléfono, activar las **opciones de desarrollador** y, dentro, la **depuración inalámbrica**.
2. En *Depuración inalámbrica → Vincular dispositivo con código de vinculación*, anotar la IP, el puerto y el código. Desde PowerShell (`adb` no está en el PATH, por eso se usa la ruta completa):

   ```powershell
   $adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
   & $adb pair    IP_DEL_TELEFONO:PUERTO_DE_VINCULACION   # pide el código
   & $adb connect IP_DEL_TELEFONO:PUERTO_DE_CONEXION      # el puerto de la pantalla principal
   & $adb devices                                         # debe aparecer como "device"
   ```

3. Redirigir el puerto (hay que repetirlo cada vez que se reconecta el teléfono). Desde cmd:

   ```bat
   "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" reverse tcp:8081 tcp:8081
   ```

4. En `local.properties`, en la raíz del proyecto, añadir esta línea y volver a sincronizar Gradle. El archivo no se sube al repositorio:

   ```properties
   api.baseUrl=http://localhost:8081/
   ```

5. Ejecutar la app con *Run*, eligiendo el teléfono.

Esto funciona en la versión de depuración, que es la única que permite HTTP sin cifrar hacia cualquier dirección.

## 4. Pruebas

La app tiene **46 pruebas unitarias**: el cálculo del resumen, las reglas del modo invitado, su archivo local y el traductor de errores de la API. Se ejecutan en el ordenador, sin emulador ni servidor: clic derecho sobre `app/src/test` → *Run 'Tests in...'*.

## 5. Versión firmada (APK release)

- **Generar:** *Build → Generate Signed App Bundle or APK → APK → release*. El almacén de claves (`.jks`) y sus contraseñas se guardan **fuera del proyecto** y nunca se suben al repositorio (el `.gitignore` los excluye).
- **Verificar** (desde Git Bash):

  ```bash
  "$LOCALAPPDATA/Android/Sdk/build-tools/37.0.0/apksigner.bat" verify --verbose --print-certs app-release.apk
  ```

- **Instalar** (desde PowerShell, con el teléfono conectado como en el paso 3). Si está instalada la versión de depuración, que está firmada con otra clave, hay que desinstalarla antes:

  ```powershell
  & $adb uninstall com.bosch.finanzas
  & $adb install ruta\al\app-release.apk     # debe responder "Success"
  ```

La versión release solo permite HTTP sin cifrar hacia `10.0.2.2`. Mientras el servidor no esté publicado con HTTPS, en un teléfono **solo funciona el modo invitado**, que no necesita servidor.

## Problemas frecuentes

| Síntoma | Solución |
|---|---|
| La app muestra «No se pudo conectar con el servidor» | Comprobar que el servidor está arrancado; en un teléfono, repetir `adb reverse` y revisar `local.properties` |
| PowerShell no reconoce `adb` | Usar la ruta completa de `adb.exe`, como en el paso 3 |
| No se puede instalar el APK release | Desinstalar antes la versión de depuración |
| El APK release no conecta con el servidor | Usar el modo invitado o la versión de depuración |
