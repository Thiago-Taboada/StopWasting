# StopWasting — Especificación

App Android que bloquea las apps que elijas. Para usarlas hay que escanear una tag NFC que está en otro cuarto.

- **Plataforma:** solo Android.
- **Stack:** Kotlin + Jetpack Compose (sin Flutter).
- **Objetivo:** uso personal al principio, pero preparada para Google Play desde el primer día.

---

## 1. Bloqueo

- **Detección:** un servicio en primer plano (foreground service) consulta `UsageStatsManager` cada ~0,5 s para saber qué app está delante.
- **No se usa `AccessibilityService`**: Google Play exige una declaración especial y hay riesgo de rechazo.
- **Pantalla de bloqueo:** es propia y se muestra encima de la app bloqueada.
- **Primer uso:** bienvenida, permisos, primera tag y apps que bloquear. Tag y apps se pueden dejar para después. Solo sale una vez.
- **Permisos** (se piden en el primer uso):
  - Acceso de uso (`PACKAGE_USAGE_STATS`).
  - Mostrar sobre otras apps (`SYSTEM_ALERT_WINDOW`).
  - Notificaciones (opcional), para el aviso de 1 minuto y para ver los usos que quedan hoy ("Quedan 3 usos hoy").
- **Limitación aceptada:** la app bloqueada puede verse ~0,5 s antes de que aparezca la pantalla de bloqueo.

### Contenido de la pantalla de bloqueo
*(Los textos y el diseño finales están por definir.)*
- Cooldown restante ("Espera X min") o aviso de que ya puedes escanear.
- Usos de hoy y usos restantes.
- Penalizaciones aplicadas hoy y su motivo.
- Acceso al desbloqueo de emergencia.

### Encender y apagar

- El bloqueo se apaga y enciende en Ajustes. **Encenderlo** es inmediato. **Apagarlo** empieza **al día siguiente**, "solo mañana" (vuelve solo) o hasta encenderlo, tras una única confirmación, y se puede cancelar hasta entonces.
- **Aviso:** una notificación 1 min antes de que acabe el desbloqueo, si hay una app bloqueada en uso. Activado por defecto; no sale en desbloqueos de 1 min.
- El permiso de notificaciones es opcional: el bloqueo funciona sin él.

## 2. Tags NFC

- Máximo **2 tags**: una principal y una de repuesto.
- Al emparejar una tag se guarda su **UID**. Solo se aceptan tags emparejadas.
- **Sin ninguna tag emparejada no se bloquea nada**, porque no habría forma normal de desbloquear. El bloqueo empieza, o vuelve, al emparejar una.
- La primera tag se empareja sin más. Para **añadir o eliminar** tags cuando ya hay alguna emparejada, primero hay que escanear una tag emparejada (evita emparejar una tarjeta cualquiera para hacer trampa).
- **La única tag no se puede eliminar, solo sustituir** (escanear la actual y luego la nueva); si no, eliminarla liberaría todo al momento.
- **Tag perdida:** con la otra tag se puede eliminar la perdida y emparejar una nueva.
- **Si se pierden las dos:** hay una cuenta atrás de **24 h**, que se inicia desde la sección "Tags" tras confirmarlo.
  - Escanear una tag emparejada (en esa sección o en la pantalla de bloqueo) la cancela.
  - El bloqueo sigue activo durante la espera; queda la emergencia diaria.
  - Al terminar, hay que confirmar la pérdida: se olvidan las tags y las apps quedan libres hasta emparejar otra, como la primera vez.
  - Se mide igual que el timer: con el reloj monotónico mientras no se reinicia el teléfono.

## 3. Timer

| Regla | Valor por defecto | Configurable |
|---|---|---|
| Duración del desbloqueo | 5 min de tiempo real desde el escaneo | Sí |
| Cooldown | 30 min, contados desde que acaba el desbloqueo | Sí |
| Límite diario | 6 desbloqueos | Sí |

- **Cambios de configuración:** los cambios que **relajan** reglas se aplican al **día siguiente**; los que las **endurecen**, al momento.
- **Medición del tiempo:** se usa el reloj monotónico del sistema (`SystemClock.elapsedRealtime`), no la hora visible, para que no sirva de nada cambiar la hora del teléfono. Mientras no se reinicia, también el día y el cooldown se calculan a partir de ese reloj. Tras un reinicio se usa la hora del teléfono, de modo que el cooldown sigue contando.
- **Día:** los usos se reinician a medianoche, hora local.
- **Rangos:** duración de 1 a 30 min, cooldown de 0 a 120 min (de 5 en 5) y límite de 1 a 20 al día. Se ajustan en Ajustes → Límites.
- **Tag fuera de plazo:** si se escanea durante el cooldown o sin usos restantes, no desbloquea y la pantalla de bloqueo muestra el motivo.

## 4. Apps

- Lista de las apps instaladas con interruptores, buscador y las bloqueadas primero.
- **Bloquear** una app es inmediato y se puede deshacer durante 10 s. **Liberarla** se aplica al **día siguiente**, como los límites, y se puede cancelar hasta entonces.
- Para listarlas se consultan las apps con actividad de launcher (`<queries>`), **no** `QUERY_ALL_PACKAGES`.
- Las apps esenciales (llamadas, mensajes, mapas, banco) no deberían bloquearse; el usuario es quien decide.
- El navegador se puede bloquear como cualquier otra app. El bloqueo de webs concretas (VPN local) queda fuera del alcance por ahora.

## 5. Fuera de casa

La tag se queda en casa, así que lejos de ella las apps elegidas se abren sin escanearla. Viene apagado y es opcional.

- **Casa:** se guarda con un botón, "Estoy en casa", estando allí. Sin mapa, porque los mapas necesitan internet. Se guarda un solo punto, en el teléfono.
- **Fuera** es estar a más de **150 m**, contando el margen de error: si la ubicación es poco precisa, hay que estar más lejos.
- El usuario elige qué apps bloqueadas quedan libres fuera.
- **La ubicación se consulta solo bajo demanda**, desde la pantalla de bloqueo (que está en primer plano). Basta el permiso "mientras se usa la app"; no se pide en segundo plano.
- Se reutiliza la última ubicación si es reciente; si no, se pide una nueva. Mientras tanto se puede escanear la tag.
- Si en **~5 s** no se confirma que estás fuera (sin señal, ubicación apagada, falsificada o sin permiso), **sigue bloqueada**.
- Confirmado, la app queda libre **30 min**. Después se vuelve a comprobar. No gasta desbloqueos ni cuenta como intento.
- **Cambios:** guardar otra casa o liberar otra app se aplica al día siguiente. Quitar una app u olvidar la casa, al momento.
- **Permisos nuevos:** ubicación aproximada y precisa. Google Play exige una declaración para la precisa desde el 27 de enero de 2027. Con solo la aproximada funciona, pero hay que estar varios kilómetros más lejos.

## 6. Estadísticas

Sección "Uso". Solo muestra las **apps bloqueadas**, por semana (7 días) o por mes (30).

- **Media al día** y comparación con el periodo anterior de la misma duración, en total y por app. Solo cuentan los **días completos**: hoy no entra, porque un día a medias siempre parecería una mejora. Si el periodo anterior no está entero, no se compara.
- **Tiempo por día**, con hoy incluido y la media marcada.
- **Veces que resististe:** intentos de abrir una app bloqueada menos los desbloqueos (con tag y de emergencia). Abrir la misma app otra vez en menos de 5 min es el mismo intento. Que el bloqueo salte al acabar un desbloqueo no es un intento.
- **Cuándo lo intentas:** intentos en franjas de 2 h, a partir de 10 intentos.
- El mes se ofrece cuando hay más de una semana de historial.
- **Origen de los datos:** el tiempo de uso sale de los eventos de `UsageStatsManager` (pasar a primer plano, salir y apagar la pantalla). Android solo guarda unos días de eventos, así que la app copia un **resumen diario de todas las apps** en Room cada 6 h y al abrir la pestaña. Un día guardado nunca baja: si el sistema ya borró parte de sus eventos, se conserva el valor mayor. Se guardan todas las apps, no solo las bloqueadas, para tener historial si se bloquea una app más adelante.
- Los eventos propios (intentos, desbloqueos, emergencias) se guardan en Room al momento.
- No se borra nada automáticamente; desinstalar la app lo borra todo.

## 7. Vías de escape y modo estricto

Filosofía: **fricción, no cárcel**. No se usa administrador de dispositivo.

| Trampa | Tratamiento |
|---|---|
| Desinstalar o borrar datos | Se acepta (se reinicia todo) |
| Quitar un permiso necesario (uso o mostrar encima) | Se penaliza si no se devuelve en 1 min |
| Forzar detención | Se detecta con `ApplicationExitInfo` (`REASON_USER_REQUESTED`, Android 11+) y se penaliza. Android usa el mismo motivo al actualizar la app o quitarla de recientes, así que además se exige la descripción de una detención y que la app de delante fuera Ajustes. Se descubre al volver a abrir la app |
| Adelantar la hora a mano más de 5 min | Se detecta comparando con el reloj monotónico y se penaliza si la hora automática está apagada. Atrasarla no da ventaja y no cuenta |
| El sistema mata el servicio, reinicio, cambio de zona horaria | **Nunca se penaliza** ni se muestra; lo dudoso tampoco |

**Regla de oro:** solo se penaliza lo que es seguro que hizo el usuario.

### Modo estricto (opcional)
- Viene apagado. No necesita permisos nuevos.
- Solo cuenta si había algo que bloquear: con tags, apps bloqueadas y el bloqueo encendido.
- **-1 uso al día siguiente** de detectar cada trampa. La emergencia no se toca.
- Tope de **-3** al día.
- Siempre queda un mínimo de **1 uso al día**.
- Activarlo tiene efecto al momento; desactivarlo, al día siguiente. Las penalizaciones ya puestas se mantienen.
- Con el modo apagado, las trampas se registran pero no restan.
- Ajustes → Modo estricto muestra las trampas de los últimos 30 días; la pantalla de bloqueo, el motivo de los desbloqueos que faltan hoy.

## 8. Desbloqueo de emergencia

- **Dos vías**, a elegir:
  - Esperar **15 min** con la pantalla abierta (si sales o la apagas, el contador se reinicia; la pantalla no se apaga sola mientras tanto).
  - Escribir un **texto largo aleatorio**, con el pegado desactivado: 200 caracteres de mayúsculas y números, sin caracteres que se confundan (0/O, 1/I/L), que se escriben en 40 bloques de 5. No cuentan los espacios ni las mayúsculas. Se rechaza cualquier cambio que añada más de un carácter a la vez. Volver atrás conserva los bloques terminados.
- En Ajustes se elige qué vías están disponibles. Quitar una es inmediato (se puede deshacer durante 10 s); devolverla se aplica al día siguiente. Siempre queda al menos una.
- Da **5 min** de uso.
- Máximo **1 al día**, como uso **extra** que no consume los usos normales.
- **Ignora el cooldown**; al terminar, empieza un cooldown normal.
- Se registra en las estadísticas.

## 9. Orden de desarrollo

1. **Base:** proyecto, servicio de detección, pantalla de bloqueo, onboarding de permisos y selección de apps.
2. **NFC:** emparejar tags y desbloquear 5 min.
3. **Reglas del timer:** cooldown, límite diario, cambios al día siguiente y reloj monotónico.
4. **Emergencia y tag perdida.**
5. **Estadísticas.**
6. **Modo estricto.**
7. **Ubicación.**

## Pendiente de verificar

- La política actual de Google Play para apps de bloqueo: tipo de foreground service (`specialUse`) y su justificación.
- El tiempo real que tarda en obtenerse la ubicación dentro de casa.
