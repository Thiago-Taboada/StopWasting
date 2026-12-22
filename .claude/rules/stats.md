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
  - `StatsRules.summarize`: medias de días completos (hoy no cuenta), comparación solo si el periodo anterior está entero, intentos agrupados (5 min por app) y franjas de 2 h a partir de 10 intentos. Trabaja en minutos enteros para que las cifras cuadren.
- `StatsScreen` es la sección "Uso". `BarChart` dibuja las barras con `Canvas` (sin librerías): se eligen tocando o deslizando, y para el lector de pantalla es un control deslizante. El tono de las barras no elegidas es `ColorScheme.chartRest`.
- El intento se registra solo si la app de delante **cambia**; al acabar un desbloqueo con la app abierta no cuenta.

## Pendiente
- Trampas y caídas del servicio (paso 6), como nuevos tipos de `StatEventType`.
