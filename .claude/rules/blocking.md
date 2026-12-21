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
- La decisión de bloquear está en `rules/BlockRules.kt` (`shouldShowBlock`): solo dispara cuando la app de primer plano **cambia** a una bloqueada.
- `BlockActivity` vive en su propia tarea (`taskAffinity=""`, `singleTask`, fuera de recientes). Tanto el botón como "atrás" llevan al launcher.
- `BootReceiver` reinicia el servicio tras un reinicio o una actualización de la app.
- Se puede abrir una actividad desde segundo plano porque la app tiene el permiso "mostrar sobre otras apps".

## Permisos (`onboarding/`)
- `PermissionStatus.of(context)` lee los tres permisos: acceso de uso, mostrar sobre otras apps y notificaciones.
- `MainActivity` los vuelve a leer en cada `onResume`, porque se conceden en pantallas del sistema.
- El servicio arranca solo si están todos concedidos (`BlockerService.startIfAllowed`).

## Pendiente
- El desbloqueo con NFC (paso 2) y las reglas del timer (paso 3) se conectan en `shouldShowBlock` y en `BlockActivity`.
