---
paths:
  - app/src/main/java/io/github/thiagotaboada/stopwasting/blocking/**
  - app/src/main/java/io/github/thiagotaboada/stopwasting/onboarding/**
  - app/src/main/java/io/github/thiagotaboada/stopwasting/rules/**
  - app/src/main/java/io/github/thiagotaboada/stopwasting/timer/**
  - app/src/main/AndroidManifest.xml
---

# Área: bloqueo

## Cómo funciona
- `BlockerService` (foreground service, tipo `specialUse`) consulta `UsageStatsManager.queryEvents` cada 500 ms con una ventana de 5 s y toma el último `ACTIVITY_RESUMED` como app en primer plano.
- La decisión de bloquear está en `rules/BlockRules.kt` (`shouldShowBlock`): dispara cuando la app de primer plano **cambia** a una bloqueada, o cuando la app de delante **deja de estar permitida** (termina el desbloqueo, o el bloqueo vuelve a medianoche). Nunca durante un desbloqueo.
- **Interruptor y emergencia** (`rules/ProtectionRules.kt`, con tests, y `ProtectionStore`): apagar el bloqueo empieza al día siguiente, por un día o hasta encenderlo; encender es inmediato. Quitar un método de emergencia es inmediato, devolverlo se aplica al día siguiente y siempre queda uno. Con un solo método, `EmergencyScreen` lo abre directamente.
- **Aviso de 1 minuto** (`NoticeRules`): el servicio lo decide una vez, al empezar el último minuto, y solo si hay una app bloqueada delante. Canal propio de importancia alta.
- **Sin ninguna tag no se bloquea nada**, ni con el bloqueo apagado (`BlockListRules.enforced`). La notificación permanente dice entonces "En pausa"; si no, los usos que quedan hoy, con la penalización ya restada (`BlockerService.statusText`). No menciona el bloqueo a propósito. Las apps en vigor hoy también salen de ahí; ver `apps.md`.
- **Desbloqueo:** al escanear una tag emparejada en `BlockActivity`, `UnlockStore.startUnlock()` comprueba las reglas y guarda la sesión en una sola transacción de DataStore. Si las reglas no lo permiten, no pasa nada y la pantalla ya muestra el motivo.
- **Reglas del timer** (`rules/UnlockRules.kt`, con tests): duración, cooldown desde el final del desbloqueo y límite diario. La sesión se mide con `elapsedRealtime` y va ligada a `Settings.Global.BOOT_COUNT`. `trustedWallMs` deriva la hora del reloj monotónico mientras dura el arranque, así que cambiar la hora no da un día nuevo ni salta el cooldown. Tras reiniciar se usa la hora del teléfono.
- **Configuración** (`rules/TimerConfig.kt` y `timer/`): `ConfigRules.change` aplica enseguida lo que endurece (campo por campo) y deja el resto como `pending` para el día siguiente. `LimitsScreen` (Ajustes → Límites) edita un borrador y lo guarda con un botón; cada ajuste muestra el valor de hoy si es distinto.
- **Emergencia** (`EmergencyScreen`, `rules/EmergencyRules.kt` y `UnlockRules.startEmergency`): se abre desde la pantalla de bloqueo. Esperar 15 min (se reinicia en `onPause`) o escribir el texto aleatorio en 40 bloques de 5: `EmergencyRules.type` avanza al acertar un bloque y rechaza cualquier cambio que inserte más de un carácter (pegar). Los bloques terminados se conservan al volver a elegir método. `UnlockState.emergencyDay` limita a una al día; no suma usos y se convierte en el último desbloqueo, así que le sigue el cooldown normal.
- **Pantalla de bloqueo:** `LockedScreen` muestra un solo estado, en este orden: sin desbloqueos, en espera, NFC apagado y lista para escanear (con el error de tag incorrecta).
- `BlockActivity` se refresca cada segundo para la cuenta atrás. El *reader mode* sigue activo aunque no se pueda desbloquear, para que no se abra el visor de tags del sistema.
- Todas las stores comparten la misma instancia de DataStore (`data/Settings.kt`).
- `BlockActivity` vive en su propia tarea (`taskAffinity=""`, `singleTask`, fuera de recientes). Tanto el botón como "atrás" llevan al launcher.
- `BootReceiver` reinicia el servicio tras un reinicio o una actualización de la app.
- Se puede abrir una actividad desde segundo plano porque la app tiene el permiso "mostrar sobre otras apps".

## Permisos (`onboarding/`)
- `OnboardingScreen` (paso 1 del primer uso, o sola si falta un permiso al abrir) y `PermissionsScreen` (Ajustes → Permisos) comparten las filas. La segunda añade "Batería sin restricciones", que solo abre los ajustes de Android y no es obligatoria.
- `PermissionSettings.kt` abre la página de uso de la propia app y, en "mostrar encima", pide a Ajustes que baje hasta ella con extras no documentados; si el fabricante los ignora, sale la lista normal.
- `PermissionStatus.of(context)` lee los tres permisos: acceso de uso, mostrar sobre otras apps y notificaciones.
- `MainActivity` los vuelve a leer en cada `onResume`, porque se conceden en pantallas del sistema.
- El servicio arranca con los dos imprescindibles (`canBlock`: uso y mostrar encima). Las notificaciones son opcionales.
- `MainActivity` (`Root`) decide una vez al abrir: primer uso, permisos o la app. Si se retira un permiso con la app abierta, Ajustes lo avisa.

## Primer uso (`onboarding/`)
- `FirstRunScreen`: bienvenida, permisos (1/3), tag (2/3), apps (3/3) y "Guarda la tag lejos". Tag y apps se pueden dejar con "Ahora no"; sin tag, la última pantalla no sale. Las apps se bloquean al pulsar el botón, no al marcarlas.
- `FirstRunStore` guarda si se completó. Quien ya tenía tags o apps antes de existir el primer uso no lo ve. Cerrar a medias lo repite, sin perder la tag ya emparejada.
- Para probarlo sin borrar datos: variante `preview` (`gradlew installPreview`), una app aparte llamada "StopWasting prueba".

## Modo estricto (`rules/StrictRules.kt`, con tests)
- `CheatWatcher` corre dentro del servicio: al arrancar revisa los cierres anteriores y luego, cada 5 s, los permisos y la hora. `MainActivity` revisa los permisos si faltan, por si el servicio no está vivo.
- **Detención forzada:** comprobado en un Galaxy S20 FE con Android 13. `REASON_USER_REQUESTED` sale también al actualizar (`due to installPackageLI`) y al quitar de recientes (`remove task`); la detención dice `stop <paquete> due to from pid N`. Como un fabricante puede parar apps él solo, también se exige que Ajustes estuviera delante. La descripción no está documentada: si cambia, deja de contar, nunca cuenta de más.
- **Permiso:** cuenta una vez, tras 1 min sin él. **Hora:** cuenta si se adelanta más de 5 min con la hora automática apagada.
- `StrictStore` guarda el interruptor y las trampas de 30 días en DataStore, no en Room: el límite del día se calcula con ellas en la misma transacción que el desbloqueo. `StrictRules.apply` baja el límite; no toca la configuración de Límites.
