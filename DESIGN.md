---
name: StopWasting
description: Bloqueo de apps que solo se abre con una tag NFC física.
colors:
  forest-green: "#1B6B3A"
  on-forest-green: "#FFFFFF"
  mint-container: "#B4F2C1"
  on-mint-container: "#00210F"
  sage-container: "#D1E8D3"
  on-sage-container: "#0C1F12"
  dew-surface: "#F6FBF5"
  pine-ink: "#142019"
  moss-ink: "#3F4D43"
  lichen-outline: "#6F7E73"
  lichen-outline-soft: "#BFCCC2"
  dew-container: "#E9F1E9"
  chart-rest: "#58946E"
  dew-container-highest: "#DDE7DE"
  error: "#BA1A1A"
  signal-green: "#4CD478"
  on-signal-green: "#00391B"
  canopy-surface: "#032311"
  canopy-container: "#0B301B"
  chart-rest-dark: "#2F7A4A"
  canopy-container-highest: "#1C452D"
  mist-ink: "#DCEFE0"
  fern-ink: "#A9C3AF"
  fern-outline: "#73907A"
  error-dark: "#FFB4AB"
typography:
  display-medium:
    fontFamily: "Schibsted Grotesk, Roboto, sans-serif"
    fontSize: "45sp"
    fontWeight: 600
    lineHeight: "52sp"
    letterSpacing: "-0.01em"
  headline-large:
    fontFamily: "Schibsted Grotesk, Roboto, sans-serif"
    fontSize: "32sp"
    fontWeight: 600
    lineHeight: "40sp"
    letterSpacing: "-0.01em"
  headline-medium:
    fontFamily: "Schibsted Grotesk, Roboto, sans-serif"
    fontSize: "28sp"
    fontWeight: 600
    lineHeight: "36sp"
    letterSpacing: "-0.005em"
  headline-small:
    fontFamily: "Schibsted Grotesk, Roboto, sans-serif"
    fontSize: "24sp"
    fontWeight: 600
    lineHeight: "32sp"
    letterSpacing: "0sp"
  title-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "16sp"
    fontWeight: 500
    lineHeight: "24sp"
    letterSpacing: "0.15sp"
  body-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "16sp"
    fontWeight: 400
    lineHeight: "24sp"
    letterSpacing: "0.5sp"
  body-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14sp"
    fontWeight: 400
    lineHeight: "20sp"
    letterSpacing: "0.25sp"
  body-small:
    fontFamily: "Roboto, sans-serif"
    fontSize: "12sp"
    fontWeight: 400
    lineHeight: "16sp"
    letterSpacing: "0.4sp"
  label-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14sp"
    fontWeight: 500
    lineHeight: "20sp"
    letterSpacing: "0.1sp"
  label-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "12sp"
    fontWeight: 500
    lineHeight: "16sp"
    letterSpacing: "0.5sp"
  label-small:
    fontFamily: "Roboto, sans-serif"
    fontSize: "11sp"
    fontWeight: 500
    lineHeight: "16sp"
    letterSpacing: "0.5sp"
  mono:
    fontFamily: "Roboto Mono, monospace"
    fontSize: "16sp"
    fontWeight: 400
    lineHeight: "24sp"
rounded:
  xs: "4dp"
  sheet: "28dp"
  full: "999dp"
spacing:
  xs: "4dp"
  sm: "8dp"
  md: "16dp"
  lg: "24dp"
  xl: "32dp"
components:
  button-filled:
    backgroundColor: "{colors.forest-green}"
    textColor: "{colors.on-forest-green}"
    typography: "{typography.label-large}"
    rounded: "{rounded.full}"
    padding: "0 24dp"
    height: "40dp"
  button-filled-disabled:
    backgroundColor: "rgba(20, 32, 25, 0.12)"
    textColor: "rgba(20, 32, 25, 0.38)"
  button-outlined:
    textColor: "{colors.moss-ink}"
    typography: "{typography.label-large}"
    rounded: "{rounded.full}"
    padding: "0 24dp"
    height: "40dp"
  button-text:
    textColor: "{colors.forest-green}"
    typography: "{typography.label-large}"
    rounded: "{rounded.full}"
    padding: "0 12dp"
    height: "40dp"
  tab:
    textColor: "{colors.forest-green}"
    typography: "{typography.label-large}"
    height: "48dp"
  switch-off:
    backgroundColor: "{colors.dew-container-highest}"
    rounded: "{rounded.full}"
    size: "52dp x 32dp"
  switch-on:
    backgroundColor: "{colors.forest-green}"
    rounded: "{rounded.full}"
  nav-bar:
    backgroundColor: "{colors.dew-container}"
    textColor: "{colors.moss-ink}"
    rounded: "{rounded.full}"
    height: "60dp"
  nav-item-active:
    textColor: "{colors.forest-green}"
    typography: "{typography.label-medium}"
  icon-button:
    textColor: "{colors.forest-green}"
    rounded: "{rounded.full}"
    size: "48dp"
  text-field-outlined:
    rounded: "{rounded.xs}"
    height: "56dp"
---

# Design System: StopWasting

## Overview

**Creative North Star: "La puerta cerrada"**

StopWasting es un umbral, no un muro. La pantalla de bloqueo es una puerta cerrada con calma: no grita, no castiga y no esconde la salida. Dice qué pasa y qué se puede hacer, y deja que la tag física haga el trabajo duro. Cada superficie debe transmitir esa firmeza serena: segura de sí misma, sin dramatismo.

La app todavía usa el **Material 3 por defecto de Compose** (morado, solo modo claro). El rediseño se hace primero en la maqueta `design/screens.html` y se pasa a Compose cuando está aprobado. La paleta de este documento es la **propuesta aprobada en la maqueta**: verde del icono sobre neutros vegetales, con esquema claro y oscuro.

Rechazos confirmados: el **morado por defecto** de Material, y los **textos que sobreexplican** (párrafos que repiten lo obvio, típicos de lo generado por IA).

**Key Characteristics:**
- Material 3; color de marca propuesto: verde del icono y neutros vegetales.
- Superficies planas: la jerarquía sale del tono, no de sombras.
- Mucho espacio vacío; el contenido se queda arriba o centrado.
- Schibsted Grotesk en títulos y cifras; Roboto en todo lo demás.
- Claro y oscuro según el sistema; el oscuro usa el fondo del icono.

## Colors

Verde del icono sobre neutros con un leve tinte vegetal. El verde se reserva para lo que se pulsa y lo que está activo. Hay dos esquemas, claro y oscuro, que siguen el ajuste del sistema; el oscuro sale del fondo del icono, no de invertir el claro. Los valores están en el frontmatter y en las variables de `design/screens.html`; cada par texto/fondo cumple WCAG AA. En Compose irán a un tema propio cuando se apruebe el rediseño.

### Primary
- **Verde bosque** (#1B6B3A, claro) y **Verde señal** (#4CD478, oscuro; es el verde del icono): botones rellenos, pestaña o destino activo, botones de texto, interruptores activados, barras del gráfico y barras de progreso.
- **Contenedor menta** (#B4F2C1, claro): reservado para zonas destacadas de marca. En oscuro, el texto sobre contenedor es la menta del icono (#D0FDD7).

### Secondary
- **Contenedor salvia** (#D1E8D3, claro / #374B3C, oscuro): fondo de las barras de progreso y de los elementos tonales.

### Neutral
- **Superficie rocío** (#F6FBF5, claro) y **Superficie dosel** (#032311, oscuro, el fondo del icono): fondo de todas las pantallas.
- **Tinta pino** (#142019, claro) y **Tinta niebla** (#DCEFE0, oscuro): títulos y texto principal.
- **Tinta musgo** (#3F4D43, claro) y **Tinta helecho** (#A9C3AF, oscuro): textos secundarios y texto de los botones con borde.
- **Contorno liquen** (#6F7E73, claro / #73907A, oscuro): bordes de campos e interruptores apagados.
- **Contorno liquen suave** (#BFCCC2, claro): separadores y borde de los botones con borde.
- **Contenedor** (#E9F1E9, claro / #0B301B, oscuro): fondo de la barra de navegación.
- **Contenedor alto** (#DDE7DE, claro / #1C452D, oscuro): fondo del interruptor apagado y segmentos vacíos del medidor de usos.
- **Error** (#BA1A1A, claro / #FFB4AB, oscuro): mensajes de error de tags y campo de texto con error.

### Named Rules
**The One Accent Rule.** Hay un único color de acento, el verde. Todo lo que se puede pulsar o lo que destaca lo usa, y nada más compite con él.

**The Canopy Rule.** El modo oscuro parte del fondo del icono (#032311) y sube de tono hacia superficies más claras; nunca es el claro invertido.

## Typography

**Display Font:** Schibsted Grotesk (OFL, archivos en `design/fonts/`), solo para títulos de pantalla y cifras grandes. Es una grotesca sobria y firme: da identidad sin dramatismo.
**Body Font:** Roboto, la del sistema, para texto, etiquetas y controles.
**Mono:** Roboto Mono, solo para el texto aleatorio de emergencia, que es un dato que hay que copiar letra a letra.

La escala es la de Material 3. La fuente de marca entra a través de los roles Display y Headline; el resto de roles no cambian.

### Hierarchy
- **Display Medium** (Schibsted 600, 45sp/52sp): cuentas atrás (bloqueo en espera y emergencia).
- **Headline Large** (Schibsted 600, 32sp/40sp): el titular de la pantalla de bloqueo ("Acerca tu tag", "Siguiente desbloqueo") y la media de Uso.
- **Headline Medium** (Schibsted 600, 28sp/36sp): el título de cada pantalla.
- **Headline Small** (Schibsted 600, 24sp/32sp): "Resististe 18 de 24 veces" y los títulos de los paneles.
- **Title Medium** (Roboto 500, 16sp/24sp): nombres de tags, permisos y de la app bloqueada.
- **Title Small** (Roboto 500, 14sp/20sp, tinta suave): títulos de sección dentro de una pantalla ("Por app", "Actividad").
- **Body Large** (Roboto 400, 16sp/24sp): texto principal, filas de apps y valores.
- **Body Medium** (Roboto 400, 14sp/20sp): explicaciones y etiquetas de cifras.
- **Body Small** (Roboto 400, 12sp/16sp): el UID de la tag, "Bloqueada" y el contador del campo de texto.
- **Label Large / Medium / Small** (Roboto 500, 14, 12 y 11sp): botones, barra de navegación, cabeceras de tabla y días del gráfico.

### Named Rules
**The Tabular Rule.** Toda cifra que cambia (tiempos, contadores, valores de Límites) usa números tabulares, para que no baile al actualizarse.

## Layout

- Una columna a todo el ancho, sin rejilla.
- **Espaciado:** 16dp entre bloques (Tags, Uso, emergencia), 8dp en Límites y 24dp en el onboarding.
- **Filas de apps:** 8dp arriba y abajo, icono de 40dp y 16dp entre icono y nombre.
- **Bloqueo y emergencia:** el contexto arriba, lo principal en el centro y las salidas abajo, en la zona del pulgar.
- La pantalla principal usa una barra de navegación inferior flotante con cuatro destinos (Apps, Tags, Uso, Ajustes). Cada destino tiene su título en Headline Medium arriba.
- **Márgenes:** 24dp horizontales en todas las pantallas.

## Elevation & Depth

Plano. No hay sombras en ninguna pantalla. La separación se consigue con el separador de 1dp bajo las pestañas, los bordes de los controles y el tono de la superficie.

### Named Rules
**The Flat Threshold Rule.** Nada se eleva con sombra. Si algo necesita destacar, lo hace con tono de superficie o con el color de acento, siguiendo la elevación tonal de Material 3.

## Shapes

- **Pastilla** (radio completo): botones, botones de icono, interruptores, la barra de navegación, segmentos del medidor y barras de progreso.
- **Esquinas mínimas** (4dp): el campo de texto y las barras del gráfico.
- Los iconos de apps llegan del sistema con la forma que ponga cada launcher.

## Components

### Buttons
Estándar de Material 3, en forma de pastilla de 40dp de alto.
- **Relleno:** fondo verde y texto en contraste. Es la acción principal: "Añadir tag", "Ir al inicio", "Conceder", las dos opciones de emergencia y "Guardar".
- **Desactivado:** fondo gris al 12 % y texto al 38 % ("Guardar" sin cambios).
- **Con borde:** borde contorno suave y texto en tinta suave. Para acciones secundarias o de vuelta: "Eliminar" y "Volver".
- **De texto:** texto verde sin fondo. Para acciones terciarias: "Emergencia", "He perdido mis tags" y los botones − y + de Límites.

### Navigation
Barra inferior **mínima y flotante**: una píldora de 60dp de alto, separada 16dp de los lados y 12dp de abajo, con fondo contenedor y borde de 1dp en contorno liquen suave, sin sombra. Cuatro destinos (Apps, Tags, Uso y Ajustes) con icono de trazo propio (24dp, trazo 1.8) y al menos 48dp de zona táctil.
- **Activo:** icono y nombre en verde (Label Medium) y un punto de acento de 4dp debajo.
- **Inactivos:** solo el icono, en tinta suave. Su nombre sigue disponible para el lector de pantalla.
- **Letra grande:** el nombre activo nunca se parte; su destino se ensancha y la píldora crece en alto.
- El icono de Tags es el marco de escaneo de la marca.

### Switch
El interruptor de Material 3, en las filas de la pestaña Apps. Apagado: fondo contenedor alto, borde contorno y círculo pequeño. Encendido: fondo verde y círculo en contraste, grande.

### Search
Buscador en píldora de 56dp (contenedor alto, icono de lupa) encima de la lista de apps. La lista se divide en "Bloqueadas" (primero) y "Todas", con títulos en Title Small.

### Information Sheet
Las reglas que se leen una vez no ocupan la pantalla: van detrás de un botón ⓘ (icono de trazo en tinta suave, 48dp) junto al título, como máximo uno por pantalla. Abre un panel inferior con esquinas superiores de 28dp, fondo contenedor, tirador, título en Headline Small, uno o dos puntos (Title Medium + una o dos frases en Body Medium) y "Entendido". Se cierra también tocando fuera o con "atrás". Cada panel responde a una sola pregunta, que es su título ("¿Qué hacer si pierdes una tag?"), y las reglas llevan un ejemplo o su porqué. Lo tienen Tags, Límites y Emergencia · elegir.

### Tag Scan Sheet
Todo escaneo desde Tags (añadir, sustituir, eliminar) ocurre en un panel inferior, sin salir de la pantalla: la acción como título, el marco de escaneo a 160dp con la tag dentro, una frase con qué escanear y "Cancelar". Si hay dos escaneos, lleva el indicador de pasos ("Paso 1 de 2"). El error sale bajo la frase y se puede volver a escanear sin tocar nada. Con el NFC apagado, el marco se apaga y aparece "Activar NFC".

### Lost Tags
"He perdido mis tags" abre un panel de confirmación. Durante las 24 horas, la pantalla Tags muestra solo el marco apagado con la cuenta atrás (Headline Large) y cómo cancelarla. Al terminar, el marco se enciende a 00:00:00 y "Confirmar la pérdida" dice lo que va a pasar.

### Snackbar
Confirma lo que ocurre sin que se haya pulsado nada, como escanear una tag que se daba por perdida. Fondo tinta pino con texto en superficie (invertidos en oscuro), esquinas de 4dp, encima de la barra de navegación. Si lleva acción, va a la derecha en el verde del otro tema (Label Large, 48dp de zona táctil).

### Settings
"Ajustes" agrupa lo que se toca poco. Arriba, el estado del bloqueo: el marco de escaneo a 56dp (encendido o apagado), el estado en Title Medium, un detalle en Body Medium y el interruptor. Debajo, filas de 56dp en dos grupos con título en Title Small: **Bloqueo** y **Aplicación**. Cada fila lleva el nombre en Body Large, el valor actual en Body Medium y una flecha o un interruptor.
- **Subpantallas:** Límites y Permisos. Sin barra de navegación, con flecha de volver sobre el título.
- **Elegir entre opciones** (tema, cuándo apagar): panel inferior con botones de opción.
- **Falta un permiso:** el marco se apaga, "El bloqueo no funciona", qué falta en color de error y el botón "Conceder". Sin interruptor, porque no serviría.
- **Sin tags:** igual, con "Aún no se bloquea nada", "Falta emparejar una tag" en tinta suave y el botón "Emparejar tag".

### Pending Changes
Lo más estricto se aplica al momento; lo más permisivo, al día siguiente. El control muestra lo que has pedido y el texto de debajo, lo que está en vigor hoy ("Hoy: 5 min", "Bloqueada hasta mañana", "Se apaga mañana"). Volver a ponerlo como estaba cancela el cambio.
**Deshacer:** lo que se endurece con un solo toque (bloquear una app, quitar un método de emergencia, encender el bloqueo) muestra un snackbar con "Deshacer" durante 10 segundos.
Apagar el bloqueo pide una sola confirmación. "Mantener encendido" es la acción principal y "Apagar mañana", la secundaria, las dos dichas con claridad.

### Inputs
Campo de texto con borde de 56dp de alto, solo en la emergencia por texto. En rojo de error cuando lo escrito deja de coincidir, y con el contador "n / 200" debajo.

### Stepper (Límites)
Fila con el nombre del ajuste a la izquierda y, a la derecha, botones de icono − y + (48dp de zona táctil, iconos dibujados, nunca glifos de texto) alrededor del valor. El valor ocupa una columna fija de 64dp con cifras tabulares, para que los tres ajustes queden alineados.

### Signature: pantalla de bloqueo
De arriba abajo: la app bloqueada (icono de 32dp, nombre en Title Medium y "Bloqueada" en Body Small), el **marco de escaneo** del icono a 232dp en el centro y, abajo en la zona del pulgar, el medidor de usos y las salidas.
- **Lista para escanear:** marco en verde con el círculo tachado del icono dentro (contorno suave) y "Acerca tu tag" en Headline Large.
- **En espera:** marco en contorno suave, sin círculo, con la cuenta atrás en Display Medium dentro, y "Siguiente desbloqueo" debajo.
- **Medidor de usos:** un segmento de 6dp por desbloqueo del límite diario (verde los usados, contenedor alto los libres) y el texto "n de m desbloqueos hoy", para no depender del color.
- **Salidas:** "Ir al inicio" como botón con borde a todo el ancho (48dp) y "Emergencia" como botón de texto.
- **Tag incorrecta:** el estado "lista para escanear" con "Esa tag no está emparejada." en color de error bajo el titular.
- **NFC apagado:** marco y círculo apagados, "Activa el NFC" y el botón relleno "Activar NFC".
- **Sin desbloqueos:** marco y círculo tachado apagados, "Sin desbloqueos hoy" y "Vuelven mañana.", el medidor lleno y, si la emergencia ya se usó, su botón desactivado como "Emergencia usada hoy".
La espera de emergencia reutiliza el marco en espera con su propia cuenta atrás.

### Signature: emergencia por texto
Se escribe bloque a bloque: "Bloque n de 40" en Label Medium, el bloque actual en Roboto Mono a 45sp (lo ya escrito en verde) y los dos siguientes debajo en tinta suave. El campo de texto y una barra de progreso quedan justo encima del teclado.

### Primer uso
Bienvenida, permisos, tag, apps y listo. Los tres pasos centrales llevan un indicador de 3 segmentos (el mismo que el medidor de usos) con "Paso n de 3". Cada pantalla tiene una sola acción principal a todo el ancho, abajo. La bienvenida y la pantalla final reutilizan el marco de escaneo; el paso de la tag muestra una tag dibujada dentro del marco. El paso de la tag se puede saltar ("Ahora no"); los permisos no.

### Empty States
Centrados, a 96dp del título: un motivo de la marca (el marco de escaneo apagado, o el icono de la sección en contorno), el estado en Title Medium, una frase en Body Medium y, si hay algo que hacer, un botón relleno. Ejemplos: "Sin tags" con "Emparejar tag", y "Aún no hay datos" sin acción.

### Signature: Uso
La pantalla responde a cuatro preguntas, en este orden: ¿voy mejor?, ¿qué días?, ¿cuántas veces resistí?, ¿con qué app y a qué hora? El selector "Semana / Mes" (segmentos en pastilla, el elegido relleno en verde) cambia todo lo de abajo a la vez.
- **Media al día:** la cifra en Headline Large y la diferencia con el periodo anterior escrita con palabras ("19 min menos que la semana anterior"). Nunca en rojo ni con iconos de premio.
- **Barras por día:** 128dp de alto, 24dp de ancho como máximo, 4dp de radio arriba y base recta. Un solo tono: la barra elegida en el acento y el resto en un verde más apagado (`chart-rest`, contraste 3:1 con el fondo). La media es una línea discontinua en tinta suave con su nombre.
- **Leer un valor:** al abrir está elegido hoy. Se toca, se desliza el dedo o se usan las flechas, y el día y su tiempo aparecen encima del gráfico. Para el lector de pantalla es un control deslizante que dice "Viernes: 2 h 24 min".
- **"Resististe n de m veces":** Headline Small, una barra de 12dp en dos partes y debajo cómo fueron los desbloqueos.
- **Por app:** icono, nombre, media al día, barra de 6dp proporcional a la primera y su diferencia.
- **Cuándo lo intentas:** la franja con más intentos en una frase y 12 barras de 2 horas, con el mismo comportamiento.
- **Primeros días:** sin selector, sin comparación y sin horas hasta que haya datos suficientes.

## Do's and Don'ts

### Do:
- **Do** usar los componentes de Material 3 y los roles de color del tema en lugar de valores sueltos.
- **Do** comprobar cada pantalla en claro y en oscuro.
- **Do** mantener las superficies planas, sin sombras (The Flat Threshold Rule).
- **Do** un solo acento para todo lo que se puede pulsar (The One Accent Rule).
- **Do** usar la escala de Material, con Headline Medium (Schibsted Grotesk, 28sp) para el título de cada pantalla y Roboto para el resto.
- **Do** espaciar en múltiplos de 8dp (8, 16, 24, 32).

- **Do** dejar que las filas con controles (Límites, tags) pasen el texto a su propia línea cuando no cabe, en vez de partir palabras.
- **Do** que toda pantalla pueda desplazarse y que los botones crezcan con su texto: con letra al 200 % nada se corta.
- **Do** reducir el marco de escaneo cuando la letra crece; el texto manda sobre la ilustración. Si lleva la cuenta atrás dentro, conserva su tamaño.
- **Do** mostrar el error junto a la acción (tag incorrecta bajo "Acerca tu tag") y dar la salida (NFC apagado con "Activar NFC").
- **Do** repartir los textos de ayuda así: si la pantalla ya lo dice, se elimina; si es una regla que se lee una vez, va en ⓘ; si cambia lo que se decide ahora (permisos, avisos con consecuencias, el valor de hoy), queda a la vista.

### Don't:
- **Don't** usar el morado por defecto de Material (#6750A4) como color de marca en el rediseño.
- **Don't** esconder en ⓘ un aviso que evita perder algo, como que la espera de emergencia se reinicia al salir.
- **Don't** escribir textos que sobreexplican: una frase corta que diga qué pasa y qué se puede hacer, nada de párrafos que repiten lo obvio.
- **Don't** añadir sombras para separar contenido.
- **Don't** fijar tamaños de letra a mano fuera de la escala de Material.
- **Don't** usar Schibsted Grotesk en texto corrido, botones o etiquetas.
