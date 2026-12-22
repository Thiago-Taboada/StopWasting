---
paths:
  - app/src/main/java/io/github/thiagotaboada/stopwasting/nfc/**
  - app/src/main/java/io/github/thiagotaboada/stopwasting/rules/TagRules.kt
---

# Área: tags NFC

- `NfcScanEffect` activa el *reader mode* (todas las tecnologías y sin comprobar NDEF) solo mientras la pantalla está en primer plano y `enabled` es true. Entrega el UID en hexadecimal en el hilo principal.
- `rememberNfcEnabled` dice si el NFC está encendido (se comprueba en cada `onResume`) y `openNfcSettings` abre sus ajustes.
- `TagStore` guarda los UID en DataStore (`paired_tags`) como texto separado por comas, para conservar el orden. La primera es la principal.
- `TagRules` (Kotlin puro, con tests) controla el flujo:
  - La primera tag se empareja sin más.
  - Para **añadir o eliminar** una tag con alguna ya emparejada, primero hay que escanear una tag emparejada. Así no se puede emparejar una tarjeta cualquiera para hacer trampa.
  - Máximo 2 tags y sin duplicados.
  - La única tag no se puede eliminar, solo **sustituir**: se escanea la actual y luego la nueva, y hasta entonces la actual sigue emparejada.
- `TagsScreen` es la sección "Tags" de `MainActivity`. Todo escaneo ocurre en `ScanSheet`.
- **Recuperación** (`RecoveryRules`, con tests): "He perdido mis tags" guarda un `ClockMark` en `TagStore`. Escanear una tag emparejada lo cancela (`TagsScreen` y `BlockActivity`). Mientras dura, la pantalla solo muestra la cuenta atrás. Pasadas 24 h, "Confirmar la pérdida" llama a `finishRecovery()`, que borra las tags: sin tags no se bloquea nada, y se empareja una nueva sin autorización.
