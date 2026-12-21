# Pendiente de programar

Comportamientos que la maqueta ya muestra y la app todavía no tiene. Se hacen cuando el diseño esté aprobado. Los textos están en [copy.md](copy.md) y el estilo en [DESIGN.md](../DESIGN.md).

## Cambios de reglas

Llevan test y hay que actualizar `SPEC.md`.

- [ ] **Sin ninguna tag emparejada no se bloquea nada.** Decidido. Vale para los dos casos:
  - **Tras perder las dos:** pasadas las 24 h, al confirmar la pérdida se olvidan las tags y las apps quedan libres.
  - **Primer uso con "Ahora no":** el bloqueo no empieza hasta emparejar la primera tag. En ese caso tampoco se muestra "Guarda la tag lejos".
  - Al emparejar una tag, el bloqueo empieza o vuelve solo, con las apps ya elegidas.
  - Hoy la app bloquea aunque no haya tags. Afecta a `BlockRules`, `BlockerService` y SPEC §1 y §2.

- [ ] **La última tag no se puede eliminar, solo sustituir.** Decidido: si se pudiera eliminar, las apps quedarían libres al momento.
  - Con una tag, su botón es "Sustituir": se escanea la actual, luego la nueva, y se cambian en un paso. Si se cancela a mitad, la actual sigue emparejada.
  - Con dos tags, cada una tiene "Eliminar", como ahora.
  - Afecta a `TagRules` (con tests) y SPEC §2.

## Por decidir

- [ ] **Desbloquear una app desde la lista es inmediato.** Apagar su interruptor en Apps la libera al momento, sin tag ni espera. Propuesta: tratarlo como un cambio permisivo, que se aplica al día siguiente, igual que en Límites.

## Interfaz

- [ ] Confirmación antes de iniciar las 24 horas de "He perdido mis tags"; hoy empiezan al primer toque.
- [ ] Panel de escaneo en Tags para añadir, sustituir y eliminar, con el estado de NFC apagado.
- [ ] Mientras dura la cuenta atrás, Tags muestra solo la cuenta, sin la lista ni sus botones. Escanear una tag emparejada la cancela y muestra un aviso, también cuando ya ha terminado y falta confirmar.
- [ ] Primer uso en cinco pantallas; guardar que ya se completó para no repetirlo.
- [ ] Emergencia por texto bloque a bloque, con avance automático y "No se puede pegar." solo al intentarlo.
- [ ] Buscador de apps y lista dividida en "Bloqueadas" y "Todas".
- [ ] "Hoy: …" en cada ajuste de Límites con un cambio pendiente.
- [ ] Pantalla de bloqueo: nombre e icono de la app, medidor de desbloqueos y los estados en espera, sin desbloqueos, tag incorrecta, NFC apagado y emergencia usada.
- [ ] Paneles de información (ⓘ) en Tags, Límites y Emergencia.
- [ ] Barra de navegación flotante a medida, con nombres para el lector de pantalla y espacio para la barra de gestos.
- [ ] Tema propio claro y oscuro, con Schibsted Grotesk incluida en la app.
