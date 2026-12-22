---
paths:
  - app/src/main/java/io/github/thiagotaboada/stopwasting/away/**
  - app/src/main/java/io/github/thiagotaboada/stopwasting/rules/AwayRules.kt
---

# Área: fuera de casa

- Reglas en `rules/AwayRules.kt` (con tests): distancia haversine; se está fuera solo si se cumple con los errores de los dos puntos en contra. La primera casa vale al momento (aún no hay apps libres); otra casa o liberar una app, al día siguiente. Olvidar la casa borra también las apps, para que no sirva de atajo.
- `Locator` usa el `LocationManager` del sistema, sin la librería de Google. Mira lo último conocido (máximo 2 min) y pide un punto a cada fuente. Descarta ubicaciones falsas. Comprobar tarda 5 s como mucho; guardar la casa, 15 s.
- **Solo se consulta con `BlockActivity` o `AwayScreen` delante.** El servicio nunca lee la ubicación: no es de tipo `location` ni hay permiso en segundo plano. No cambiar esto sin hablarlo.
- `BlockActivity` comprueba si la app está entre las libres. Si se está fuera, guarda un pase de 30 min (`AwayStore.startPass`, reloj monotónico, no sobrevive a un reinicio) y se cierra. El servicio quita esas apps de las bloqueadas mientras dura.
- El intento de abrir una app que puede quedar libre lo registra `BlockActivity`, cuando sabe que no se está fuera (`EXTRA_LOG_ATTEMPT`). El resto los registra el servicio.
- La casa se guarda en DataStore. Las copias de seguridad de Android están apagadas en el manifest para que no salga del teléfono.
