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
  dew-container-highest: "#DDE7DE"
  error: "#BA1A1A"
  signal-green: "#4CD478"
  on-signal-green: "#00391B"
  canopy-surface: "#032311"
  canopy-container-highest: "#1C452D"
  mist-ink: "#DCEFE0"
  fern-ink: "#A9C3AF"
  fern-outline: "#73907A"
  error-dark: "#FFB4AB"
typography:
  display-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "45sp"
    fontWeight: 400
    lineHeight: "52sp"
    letterSpacing: "0sp"
  headline-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "28sp"
    fontWeight: 400
    lineHeight: "36sp"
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
    fontFamily: "monospace"
    fontSize: "16sp"
    fontWeight: 400
    lineHeight: "24sp"
rounded:
  xs: "4dp"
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
  text-field-outlined:
    rounded: "{rounded.xs}"
    height: "56dp"
---

# Design System: StopWasting

## Overview

**Creative North Star: "La puerta cerrada"**

StopWasting es un umbral, no un muro. La pantalla de bloqueo es una puerta cerrada con calma: no grita, no castiga y no esconde la salida. Dice qué pasa y qué se puede hacer, y deja que la tag física haga el trabajo duro. Cada superficie debe transmitir esa firmeza serena: segura de sí misma, sin dramatismo.

El sistema es Material 3 con un **tema propio de color** sacado del icono (verde sobre neutros vegetales, con esquema claro y oscuro), Roboto y componentes estándar. El rediseño está en marcha: el color ya es propio; la composición de las pantallas todavía es la de Material por defecto.

Rechazos confirmados: el **morado por defecto** de Material, y los **textos que sobreexplican** (párrafos que repiten lo obvio, típicos de lo generado por IA).

**Key Characteristics:**
- Material 3 con el color de marca: verde del icono y neutros vegetales.
- Superficies planas: la jerarquía sale del tono, no de sombras.
- Mucho espacio vacío; el contenido se queda arriba o centrado.
- Una sola fuente (Roboto) y la escala tipográfica de Material.
- Claro y oscuro según el sistema; el oscuro usa el fondo del icono.

## Colors

Verde del icono sobre neutros con un leve tinte vegetal. El verde se reserva para lo que se pulsa y lo que está activo. Hay dos esquemas, claro y oscuro, que siguen el ajuste del sistema; el oscuro sale del fondo del icono, no de invertir el claro. Los valores están en `ui/theme/Theme.kt` y en el frontmatter; cada par texto/fondo cumple WCAG AA.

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
- **Contenedor alto** (#DDE7DE, claro / #1C452D, oscuro): fondo del interruptor apagado.
- **Error** (#BA1A1A, claro / #FFB4AB, oscuro): mensajes de error de tags y campo de texto con error.

### Named Rules
**The One Accent Rule.** Hay un único color de acento, el verde. Todo lo que se puede pulsar o lo que destaca lo usa, y nada más compite con él.

**The Canopy Rule.** El modo oscuro parte del fondo del icono (#032311) y sube de tono hacia superficies más claras; nunca es el claro invertido.

## Typography

**Body Font:** Roboto (la del sistema). **Mono:** la monoespaciada del sistema, solo para el texto aleatorio de emergencia.

La escala es la de Material 3 sin cambios. No hay fuente de marca.

### Hierarchy
- **Display Medium** (400, 45sp/52sp): solo la cuenta atrás de emergencia.
- **Headline Medium** (400, 28sp/36sp): el título de cada pantalla ("Apps bloqueadas", "App bloqueada"…).
- **Title Medium** (500, 16sp/24sp): subtítulos de sección y nombres de tags y permisos.
- **Body Large** (400, 16sp/24sp): texto principal, filas de apps y valores.
- **Body Medium** (400, 14sp/20sp): explicaciones y contador de desbloqueos.
- **Body Small** (400, 12sp/16sp): el UID de la tag y el contador del campo de texto.
- **Label Large** (500, 14sp/20sp): botones y pestañas.
- **Label Medium / Small** (500, 12sp y 11sp): cabeceras de la tabla de actividad y días del gráfico.

## Layout

- Una columna a todo el ancho, sin rejilla.
- **Márgenes:** 24dp en las pestañas Apps, Tags, Uso y en el onboarding; 16dp en Límites; 32dp en bloqueo y emergencia.
- **Espaciado:** 16dp entre bloques (Tags, Uso, emergencia), 8dp en Límites y 24dp en el onboarding.
- **Filas de apps:** 8dp arriba y abajo, icono de 40dp y 16dp entre icono y nombre.
- **Bloqueo:** contenido centrado vertical y horizontalmente.
- **Emergencia:** contenido arriba y centrado en horizontal.
- La pantalla principal usa cuatro pestañas fijas (Apps, Tags, Límites, Uso) en una barra de pestañas superior de 48dp.

## Elevation & Depth

Plano. No hay sombras en ninguna pantalla. La separación se consigue con el separador de 1dp bajo las pestañas, los bordes de los controles y el tono de la superficie.

### Named Rules
**The Flat Threshold Rule.** Nada se eleva con sombra. Si algo necesita destacar, lo hace con tono de superficie o con el color de acento, siguiendo la elevación tonal de Material 3.

## Shapes

- **Pastilla** (radio completo): botones e interruptores.
- **Esquinas mínimas** (4dp): el campo de texto, las barras del gráfico y las barras de progreso.
- Los iconos de apps llegan del sistema con la forma que ponga cada launcher.

## Components

### Buttons
Estándar de Material 3, en forma de pastilla de 40dp de alto.
- **Relleno:** fondo verde y texto en contraste. Es la acción principal: "Añadir tag", "Ir al inicio", "Conceder", las dos opciones de emergencia y "Guardar".
- **Desactivado:** fondo gris al 12 % y texto al 38 % ("Guardar" sin cambios).
- **Con borde:** borde contorno suave y texto en tinta suave. Para acciones secundarias o de vuelta: "Eliminar" y "Volver".
- **De texto:** texto verde sin fondo. Para acciones terciarias: "Emergencia", "He perdido mis tags" y los botones − y + de Límites.

### Navigation
Barra de pestañas superior (`PrimaryTabRow`), con cuatro pestañas de texto en verde. La activa lleva un indicador de 3dp del ancho del texto.

### Switch
El interruptor de Material 3, en las filas de la pestaña Apps. Apagado: fondo contenedor alto, borde contorno y círculo pequeño. Encendido: fondo verde y círculo en contraste, grande.

### Inputs
Campo de texto con borde de 56dp de alto, solo en la emergencia por texto. En rojo de error cuando lo escrito deja de coincidir, y con el contador "n / 200" debajo.

### Stepper (Límites)
Fila con el nombre del ajuste a la izquierda y, a la derecha, el botón −, el valor y el botón +.

### Signature: gráfico de uso
Siete barras verticales verdes de 120dp de alto, con esquinas de 4dp y un 60 % del ancho de cada columna. Debajo, el día abreviado en Label Small. Va acompañado de una lista por app con barras de progreso lineales y de una tabla de actividad de tres columnas.

## Do's and Don'ts

### Do:
- **Do** usar los componentes de Material 3 y los roles de color de `StopWastingTheme` en lugar de valores sueltos.
- **Do** comprobar cada pantalla en claro y en oscuro.
- **Do** mantener las superficies planas, sin sombras (The Flat Threshold Rule).
- **Do** un solo acento para todo lo que se puede pulsar (The One Accent Rule).
- **Do** usar la escala de Material, con Headline Medium (28sp) para el título de cada pantalla.
- **Do** espaciar en múltiplos de 8dp (8, 16, 24, 32).

### Don't:
- **Don't** usar el morado por defecto de Material (#6750A4) como color de marca en el rediseño.
- **Don't** escribir textos que sobreexplican: una frase corta que diga qué pasa y qué se puede hacer, nada de párrafos que repiten lo obvio.
- **Don't** añadir sombras para separar contenido.
- **Don't** fijar tamaños de letra a mano fuera de la escala de Material.
