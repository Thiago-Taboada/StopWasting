---
paths:
  - app/src/main/java/io/github/thiagotaboada/stopwasting/stats/**
  - app/src/main/java/io/github/thiagotaboada/stopwasting/data/AppDatabase.kt
  - app/src/main/java/io/github/thiagotaboada/stopwasting/rules/StatsRules.kt
  - app/schemas/**
---

# Área: estadísticas

- **Room** (`data/AppDatabase.kt`, versión 1): `daily_usage` (día local en epoch day + paquete → ms en primer plano) y `events` (tipo, paquete, hora, día). Room exporta el esquema a `app/schemas/`; se sube al repo. Si cambia una tabla, subir la versión y escribir una migración.
- `StatsRepository`:
  - `log(type, pkg)`: lo llaman `BlockerService` (intento bloqueado) y `BlockActivity` (desbloqueo con tag y emergencia). `BlockActivity` recibe el paquete bloqueado en `EXTRA_PACKAGE`.
  - `snapshot()`: lee los eventos del sistema de los últimos 7 días y guarda el resumen diario. Lo llaman `BlockerService` cada 6 h y `StatsScreen` al abrirse.
- Reglas puras (`rules/StatsRules.kt`, con tests):
  - `UsageRules.foregroundByPackage`: suma sesiones; un resume cierra la app que estaba delante y apagar la pantalla cierra todo.
  - `UsageRules.merge`: un día guardado nunca baja.
  - `StatsRules.summarize`: últimos 7 días contra los 7 anteriores, solo apps bloqueadas.
- `StatsScreen` es la pestaña "Uso": barras dibujadas con `Canvas` (sin librerías de gráficos), lista por app y tabla de actividad.

## Pendiente
- Trampas y caídas del servicio (paso 6), como nuevos tipos de `StatEventType`.
