# StopWasting — Reglas del proyecto

Reglas permanentes que aplican a todo el trabajo en este proyecto. Tienen prioridad sobre cualquier comportamiento por defecto.

La especificación con todas las decisiones de diseño está en [SPEC.md](SPEC.md). Léela antes de trabajar en el proyecto.

## Git
- **No** hago commits sin que el usuario lo pida explícitamente.
- **No** creo, cambio ni borro ramas sin que el usuario lo pida explícitamente.
- **No** hago push, merge, rebase ni ninguna operación que modifique el historial sin que el usuario lo pida explícitamente.
- Los commits **no llevan coautor**: nunca añadir `Co-Authored-By` ni otra atribución a Claude en commits o PRs.
- Después de cada cambio, **avisar al usuario** con un resumen corto y objetivo para que lo revise y haga el commit.

## Stack: app Android local, sin backend
- **Kotlin + Jetpack Compose**, solo Android. `minSdk 30` (Android 11).
- **Sin backend y sin permiso `INTERNET`.** Si algo llegara a necesitar red, avisar antes de añadirlo.
- Persistencia local: **Room** para eventos y estadísticas, **DataStore** para la configuración. No usar SharedPreferences.
- **Cada permiso nuevo de Android se discute con el usuario antes de añadirlo**, por sus implicaciones en Google Play.
- Nada de analítica, anuncios ni librerías de terceros que envíen datos.

## Convenciones de código
- **Código en inglés** (identificadores, nombres de clases y archivos). Los comentarios pueden ir en español.
- Las **reglas de negocio** (desbloqueo, cooldown, límite diario, penalizaciones, emergencia, cambios aplicados al día siguiente) van en **Kotlin puro, sin dependencias de Android**. Los servicios de Android y la interfaz solo las usan, nunca las reimplementan.
- Los **textos de la interfaz**, siempre en `strings.xml`, nunca escritos directamente en el código, y en los **tres idiomas**: inglés (`values/`, por defecto), español (`values-es/`) y portugués de Brasil (`values-pt/`). Se redactan primero en español.
- **Un solo módulo** de Gradle mientras no haga falta otra cosa.

## Tests
- **Tests unitarios (JUnit) obligatorios para las reglas de negocio**: cada regla nueva o modificada lleva su test.
- La interfaz y los servicios de Android no se testean salvo que se pida.

## Verificación
- Antes de dar una tarea por terminada, dejar **en verde**:
  - `gradlew assembleDebug`
  - `gradlew test`
  - `gradlew lint`, sin warnings nuevos.
- Lo que no se puede comprobar sin el teléfono real (NFC, bloqueo, ubicación, permisos) se indica **explícitamente** al usuario para que lo pruebe.

## Documentación incremental
- `SPEC.md`: qué hace la app. Se actualiza cuando cambia una decisión de diseño.
- `CLAUDE.md`: reglas y mapa del proyecto.
- Cuando exista un área, crear su documento en `.claude/rules/`, con frontmatter `paths:` para que solo se cargue al trabajar en sus archivos, y añadir su fila al mapa.
- Antes de trabajar en un área, leer su documento en lugar de recorrer todo el repo. Al cambiarla de forma relevante, actualizar el documento y el mapa.

## Mapa del proyecto

| Área | Estado | Archivos | Documento |
|---|---|---|---|
| Bloqueo, timer, emergencia, permisos y modo estricto | Pasos 1 a 4 y 6 hechos y probados en el teléfono (la resta del día siguiente, solo con tests) | `blocking/`, `timer/`, `onboarding/`, `rules/`, `data/`, `MainActivity.kt` | [.claude/rules/blocking.md](.claude/rules/blocking.md) |
| Tags NFC | Pasos 2 y 4 hechos y probados en el teléfono (la recuperación de 24 h, solo con tests) | `nfc/`, `rules/TagRules.kt`, `rules/EmergencyRules.kt` | [.claude/rules/nfc.md](.claude/rules/nfc.md) |
| Selección de apps | Paso 1 hecho y probado en el teléfono | `apps/` | [.claude/rules/apps.md](.claude/rules/apps.md) |
| Estadísticas | Paso 5 hecho y probado en el teléfono | `stats/`, `data/AppDatabase.kt`, `rules/StatsRules.kt`, `app/schemas/` | [.claude/rules/stats.md](.claude/rules/stats.md) |
| Fuera de casa | Paso 7 hecho, sin probar en el teléfono | `away/`, `rules/AwayRules.kt` | [.claude/rules/away.md](.claude/rules/away.md) |
| Interfaz y diseño | Diseño completo en la maqueta. En la app: las 6 partes hechas y probadas en el teléfono | `ui/`, `settings/`, `design/` | [.claude/rules/ui.md](.claude/rules/ui.md), [DESIGN.md](DESIGN.md), [PRODUCT.md](PRODUCT.md), [pendientes](design/pendientes.md) |

Código en `app/src/main/java/io/github/thiagotaboada/stopwasting/`.
