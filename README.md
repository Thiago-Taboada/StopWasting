# StopWasting

Bloqueador de apps para Android que exige escanear una tag NFC física para desbloquear. La tag se coloca lejos del sitio habitual de uso del teléfono, de modo que cada acceso cueste un desplazamiento.

> En desarrollo. Aún no hay una versión publicada.

## Funcionamiento

Las apps seleccionadas quedan bloqueadas por defecto. Al escanear una tag emparejada se abre una ventana de uso de duración limitada, seguida de un periodo de espera antes de poder volver a desbloquear. El número de desbloqueos diarios está limitado.

## Características

- Bloqueo por app, con selección desde la lista de apps instaladas.
- Desbloqueo mediante tag NFC (principal y de repuesto).
- Duración de uso, periodo de espera y límite diario configurables. Los cambios que relajan las reglas se aplican al día siguiente.
- Apps de uso libre fuera de casa, con la ubicación consultada solo al abrir una app bloqueada.
- Estadísticas de uso por día y por app, comparativa semanal e intentos bloqueados.
- Modo estricto opcional que penaliza la desactivación deliberada del bloqueo.
- Desbloqueo de emergencia limitado a uno al día.

## Privacidad

La app no solicita el permiso de internet. Todos los datos se guardan únicamente en el dispositivo.

## Requisitos

- Android 11 (API 30) o superior.
- Teléfono con NFC.
- Una o dos tags NFC, por ejemplo NTAG213.

## Compilación

Requiere JDK 17 y Android SDK.

```
./gradlew assembleDebug
```

## Stack

Kotlin, Jetpack Compose, Room y DataStore.

## Documentación

La especificación funcional completa está en [SPEC.md](SPEC.md).
