---
paths:
  - app/src/main/java/io/github/thiagotaboada/stopwasting/apps/**
---

# Área: selección de apps

- `AppListScreen` lista las apps con actividad de launcher (consulta declarada en `<queries>` del manifest, sin `QUERY_ALL_PACKAGES`), excluida la propia app, ordenadas por nombre.
- `BlockedAppsStore` guarda los paquetes bloqueados en DataStore (`settings`, clave `blocked_packages`). El servicio observa el mismo flujo, así que los cambios se aplican al momento.
