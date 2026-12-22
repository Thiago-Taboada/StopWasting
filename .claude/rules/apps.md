---
paths:
  - app/src/main/java/io/github/thiagotaboada/stopwasting/apps/**
---

# Área: selección de apps

- `AppListScreen` lista las apps con actividad de launcher (consulta declarada en `<queries>` del manifest, sin `QUERY_ALL_PACKAGES`), excluida la propia app, ordenadas por nombre.
- `BlockedAppsStore` guarda en DataStore las apps elegidas (`blocked_packages`) y las que se liberan mañana (`blocked_releases`, "paquete|día").
- Reglas en `rules/BlockListRules.kt` (con tests): bloquear es inmediato; liberar se aplica al día siguiente y volver a encender el interruptor lo cancela. `enforced` devuelve la lista vacía si no hay ninguna tag. El servicio calcula el día en cada vuelta, así que la medianoche se aplica sola.
- **Deshacer** (`ui/Undo.kt`): 10 s tras bloquear una app que estaba libre. Apagar el interruptor en ese plazo equivale a deshacer. Se cierra al salir de la pantalla.
- El grupo "Bloqueadas" es una foto al abrir la pantalla, para que las filas no salten. El buscador ignora mayúsculas y tildes.
