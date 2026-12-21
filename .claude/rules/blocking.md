---
paths:
  - app/src/main/java/io/github/thiagotaboada/stopwasting/blocking/**
  - app/src/main/java/io/github/thiagotaboada/stopwasting/onboarding/**
  - app/src/main/java/io/github/thiagotaboada/stopwasting/rules/**
  - app/src/main/AndroidManifest.xml
---

# Área: bloqueo

## Cómo funciona
- `BlockerService` (foreground service, tipo `specialUse`) consulta `UsageStatsManager.queryEvents` cada 500 ms con una ventana de 5 s y toma el último `ACTIVITY_RESUMED` como app en primer plano.
- La decisión de bloquear está en `rules/BlockRules.kt` (`shouldShowBlock`): dispara cuando la app de primer plano **cambia** a una bloqueada, o cuando **termina el desbloqueo** con una app bloqueada delante. Nunca durante un desbloqueo.
- **Desbloqueo:** al escanear una tag emparejada en `BlockActivity`, `UnlockStore` guarda la sesión y la pantalla se cierra. `UnlockRules` (con tests) da 5 min medidos con `elapsedRealtime` y ligados al contador de arranques (`Settings.Global.BOOT_COUNT`): reiniciar el teléfono termina la sesión y cambiar la hora no tiene efecto.
- Todas las stores comparten la misma instancia de DataStore (`data/Settings.kt`).
- `BlockActivity` vive en su propia tarea (`taskAffinity=""`, `singleTask`, fuera de recientes). Tanto el botón como "atrás" llevan al launcher.
- `BootReceiver` reinicia el servicio tras un reinicio o una actualización de la app.
- Se puede abrir una actividad desde segundo plano porque la app tiene el permiso "mostrar sobre otras apps".

## Permisos (`onboarding/`)
- `PermissionStatus.of(context)` lee los tres permisos: acceso de uso, mostrar sobre otras apps y notificaciones.
- `MainActivity` los vuelve a leer en cada `onResume`, porque se conceden en pantallas del sistema.
- El servicio arranca solo si están todos concedidos (`BlockerService.startIfAllowed`).

## Pendiente
- Las reglas del timer (paso 3): cooldown, límite diario y duración configurable, que van en `UnlockRules` y en `BlockActivity`.
