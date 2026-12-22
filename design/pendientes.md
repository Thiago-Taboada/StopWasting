# Pendiente de programar

Comportamientos que la maqueta ya muestra y la app todavía no tiene. El diseño ya está aprobado. Los textos están en [copy.md](copy.md) y el estilo en [DESIGN.md](../DESIGN.md).

## Cambios de reglas

Llevan test y hay que actualizar `SPEC.md`.

- [x] **Sin ninguna tag emparejada no se bloquea nada.** Decidido. Vale para los dos casos:
  - **Tras perder las dos:** pasadas las 24 h, al confirmar la pérdida se olvidan las tags y las apps quedan libres.
  - **Primer uso con "Ahora no":** el bloqueo no empieza hasta emparejar la primera tag. En ese caso tampoco se muestra "Guarda la tag lejos".
  - Al emparejar una tag, el bloqueo empieza o vuelve solo, con las apps ya elegidas.
  - Hoy la app bloquea aunque no haya tags. Afecta a `BlockRules`, `BlockerService` y SPEC §1 y §2.

- [x] **La última tag no se puede eliminar, solo sustituir.** Decidido: si se pudiera eliminar, las apps quedarían libres al momento.
  - Con una tag, su botón es "Sustituir": se escanea la actual, luego la nueva, y se cambian en un paso. Si se cancela a mitad, la actual sigue emparejada.
  - Con dos tags, cada una tiene "Eliminar", como ahora.
  - Afecta a `TagRules` (con tests) y SPEC §2.

- [x] **Liberar una app desde la lista se aplica al día siguiente.** Bloquearla es inmediato. Volver a encender el interruptor antes de mañana cancela el cambio. Hoy es inmediato en los dos sentidos.
- [x] **Encender y apagar el bloqueo.** Encender es inmediato; apagar empieza mañana, "solo mañana" (vuelve solo al día siguiente) o hasta encenderlo. Se puede cancelar hasta que llega. Se usa el mismo día de confianza que en Límites, para que cambiar la hora no lo adelante.
- [x] **Métodos de emergencia configurables.** Quitar uno es inmediato; volver a ponerlo, al día siguiente. Siempre queda al menos uno en vigor. Con uno solo, el botón "Emergencia" del bloqueo lo abre directamente.
- [x] **Deshacer durante 10 segundos.** Al bloquear una app, quitar un método de emergencia o encender el bloqueo. Devuelve exactamente el estado anterior, nunca algo más permisivo. Apagar el interruptor en ese plazo equivale a "Deshacer". Se pierde al salir de la pantalla. Límites no lo necesita: tiene "Guardar".
- [x] **La notificación deja de ser un permiso obligatorio.** Hoy el servicio no arranca sin ella. Es necesaria solo para el aviso de 1 minuto y para ver el bloqueo activo. En el primer uso, "Continuar" se activa con los otros dos permisos.

- [x] **Uso compara medias de días completos.** Hoy no cuenta en la media ni en la comparación, porque a mediodía siempre parecería que vas mejor. Semana: últimos 7 días contra los 7 anteriores. Mes: 30 contra 30. Si el periodo anterior no está entero, no se compara. Actualizar SPEC §6.
- [x] **Veces que resististe.** Intentos menos desbloqueos (con tag y de emergencia), nunca por debajo de cero.
  - Abrir la misma app varias veces en menos de 5 minutos cuenta como un solo intento; hoy cada apertura suma uno. Se agrupa al calcular, sin cambiar lo que se guarda.
- [x] **Hora con más intentos.** Franjas de 2 horas, con la hora que ya se guarda en cada evento. Se muestra a partir de 10 intentos.

## Interfaz

- [x] Confirmación antes de iniciar las 24 horas de "He perdido mis tags"; hoy empiezan al primer toque.
- [x] Panel de escaneo en Tags para añadir, sustituir y eliminar, con el estado de NFC apagado.
- [x] Mientras dura la cuenta atrás, Tags muestra solo la cuenta, sin la lista ni sus botones. Escanear una tag emparejada la cancela y muestra un aviso, también cuando ya ha terminado y falta confirmar.
- [x] Primer uso en cinco pantallas; guardar que ya se completó para no repetirlo.
- [x] Emergencia por texto bloque a bloque, con avance automático y "No se puede pegar." solo al intentarlo.
- [x] Buscador de apps y lista dividida en "Bloqueadas" y "Todas". Una app no cambia de grupo bajo el dedo, sino al volver a abrir la pantalla.
- [x] "Hoy: …" en cada ajuste de Límites con un cambio pendiente.
- [x] Pantalla de bloqueo: nombre e icono de la app, medidor de desbloqueos y los estados en espera, sin desbloqueos, tag incorrecta, NFC apagado y emergencia usada.
- [x] Paneles de información (ⓘ) en Tags, Límites y Emergencia.
- [x] Barra de navegación flotante a medida, con nombres para el lector de pantalla y espacio para la barra de gestos.
- [x] Tema propio claro y oscuro, con Schibsted Grotesk incluida en la app.
- [x] Pestaña Ajustes en lugar de Límites, con Límites y Permisos como subpantallas, y tema Sistema, Claro u Oscuro.
- [x] Aviso 1 minuto antes de que acabe el desbloqueo, activado por defecto. No sale si el desbloqueo dura 1 minuto.
- [x] Fila "Batería sin restricciones": abre los ajustes de batería de Android, sin pedir ningún permiso nuevo.
- [x] Ajustes sin ninguna tag: "Aún no se bloquea nada" y el botón para emparejar.
- [x] Pantalla Uso: selector semana y mes, barras que se eligen con el dedo, y el estado de los primeros días.

## Orden para pasarlo a la app

Cada parte se prueba en el teléfono antes de seguir.

1. ~~Base visual: tema, fuentes, barra flotante y Ajustes con Límites dentro.~~ Hecha.
2. ~~Pantalla de bloqueo y emergencia.~~ Hecha.
3. ~~Apps y Tags, con sus reglas.~~ Hecha.
4. ~~Resto de Ajustes: apagar el bloqueo, métodos de emergencia y aviso de 1 minuto.~~ Hecha.
5. ~~Uso.~~ Hecha.
6. ~~Primer uso.~~ Hecha.

## Modo estricto (paso 6)

Dibujado en la maqueta (`strict`, `strict-off`, `block-penalty` y la fila de Ajustes). Reglas en SPEC §7.

- [x] Comprobar en el teléfono qué registra Android al forzar la detención, al quitar la app de recientes y al actualizarla.
- [x] Reglas y tests: detectar cada trampa, restar al día siguiente (máximo 3, mínimo 1 uso) y encender o apagar el modo.
- [x] Detección en el servicio y al abrir la app, y registro.
- [x] Pantalla Modo estricto en Ajustes y motivo en la pantalla de bloqueo.

## Fuera de casa (paso 7)

Dibujado en la maqueta (`away-setup`, `away-permission`, `away`, `block-checking`, `block-location-off` y la fila de Ajustes). Reglas en SPEC §5.

- [x] Reglas y tests: distancia con margen de error, 30 min libres, cambios al día siguiente.
- [x] Permiso de ubicación (aprobado: precisa, "mientras se usa la app"), con su explicación antes de pedirlo.
- [x] Pantalla Fuera de casa en Ajustes y comprobación en la pantalla de bloqueo.
- [ ] Medir en el teléfono cuánto tarda la ubicación dentro de casa.
- [ ] Antes de publicar: declaración de ubicación precisa en Play Console y política de privacidad.
