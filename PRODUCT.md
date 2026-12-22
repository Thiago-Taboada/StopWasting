# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

- **Ahora:** el propio autor, como uso personal.
- **Después:** usuarios de Google Play que quieren cortar el uso compulsivo de redes sociales y otras apps, y aceptan una fricción física para conseguirlo.
- **Situación:** cogen el teléfono por impulso y abren una app que querían evitar. El trabajo de la app es interrumpir ese gesto y obligar a una decisión consciente.

## Product Purpose

StopWasting bloquea las apps que el usuario elige. La única forma normal de desbloquearlas es escanear una tag NFC física que está en otra habitación, lo que da un uso de tiempo limitado.

El éxito es que el usuario use menos esas apps, sin sentir que la app es una cárcel de la que tiene que escapar.

## Positioning

- **El desbloqueo es físico:** hay que levantarse e ir a por la tag. Ninguna app que se desbloquee con un toque o una contraseña ofrece esa fricción.
- **Todo es local:** no hay backend, la app no tiene permiso de internet y ningún dato sale del teléfono.
- **"Fricción, no cárcel":** no usa administrador de dispositivo, tiene una vía de emergencia diaria y una recuperación si se pierden las tags. Solo penaliza las trampas que son seguras.

## Operating Context

- La pantalla de bloqueo aparece encima de la app bloqueada en el momento del impulso. Es la superficie que más se ve, se ve muchas veces al día y casi siempre con prisa.
- El resto de la app (pestañas Apps, Tags, Límites y Uso) se abre de vez en cuando para configurar o revisar el uso.
- Hay una o dos tags NFC (por ejemplo NTAG213) emparejadas, guardadas lejos del teléfono.

## Capabilities and Constraints

- **Funciones:**
  - Elegir qué apps se bloquean.
  - Emparejar hasta 2 tags: una principal y otra de repuesto.
  - Desbloqueo con duración configurable, espera entre desbloqueos y límite diario.
  - Los cambios que relajan los límites se aplican al día siguiente.
  - Desbloqueo de emergencia una vez al día: esperar 15 min o escribir un texto aleatorio.
  - Recuperación en 24 h si se pierden las dos tags.
  - Estadísticas de uso de las apps bloqueadas.
- **Pendiente:** modo estricto con penalizaciones (paso 6) y apps libres fuera de casa según la ubicación (paso 7).
- **Técnico:**
  - Kotlin y Jetpack Compose con Material 3, Android 11 (minSdk 30) en adelante, con un solo módulo.
  - Los textos de la interfaz están en `strings.xml`, nunca en el código.
  - Sin permiso de internet, sin analítica, sin anuncios.
  - Cada permiso nuevo de Android se discute antes de añadirlo.
- **Rediseño:** existe una réplica en HTML de las pantallas actuales en `design/screens.html`. Es solo una referencia; la app real es Compose.
- **Terminología:** "tag" (no "tarjeta"), "desbloqueo", "espera" (el cooldown), "límite diario", "emergencia".

## Brand Commitments

- **Nombre:** StopWasting.
- **Icono:** un círculo verde tachado dentro de un marco de escaneo, en `app/src/main/res/drawable/ic_launcher_foreground.xml`.
- **Tono:** sobrio y neutro. Informa de qué pasa y qué se puede hacer, sin juzgar ni regañar.

## Evidence on Hand

- La especificación completa está en `SPEC.md`.
- Hay capturas reales de la app actual, enviadas en la conversación. Las pantallas están replicadas en `design/screens.html`.
- No hay testimonios, usuarios externos, métricas públicas ni presencia en Google Play. No se deben inventar.

## Product Principles

1. **Fricción, no cárcel:** cada obstáculo existe para dar tiempo a pensar, no para castigar. Siempre hay una salida legítima.
2. **Lo físico manda:** la tag es el centro del producto y la interfaz no debe ofrecer atajos que la vuelvan innecesaria.
3. **Privacidad total:** nada sale del teléfono, y la app puede decirlo con verdad.
4. **Claridad en el momento del impulso:** la pantalla de bloqueo dice en un vistazo por qué está bloqueado, cuánto falta y qué opciones hay.
5. **Honestidad con los datos:** las estadísticas muestran el uso real sin adornarlo.

## Accessibility & Inclusion

- Contraste WCAG AA en textos y controles.
- Las pantallas deben aguantar el tamaño de letra máximo de Android sin cortarse ni solaparse.
- En español, portugués (de Brasil) e inglés, según el idioma del teléfono; cualquier otro idioma usa el inglés. Los textos deben admitir traducciones más largas.
