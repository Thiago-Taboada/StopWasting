---
paths:
  - app/src/main/java/io/github/thiagotaboada/stopwasting/ui/**
  - app/src/main/java/io/github/thiagotaboada/stopwasting/settings/**
  - app/src/main/java/io/github/thiagotaboada/stopwasting/MainActivity.kt
  - app/src/main/res/**
  - design/**
---

# Área: interfaz y tema

La referencia visual es `design/screens.html` (servidor "design" de `.claude/launch.json`), el estilo está en `DESIGN.md`, los textos en `design/copy.md` y lo que falta en `design/pendientes.md`.

- **Tema** (`ui/theme/Theme.kt`): `StopWastingTheme` envuelve las dos actividades. Esquemas claro y oscuro propios, sin Dynamic Color. Lee el modo de `ThemeStore` (Sistema, Claro, Oscuro) y ajusta los iconos de las barras del sistema. `themes.xml` y `colors.xml` solo evitan el destello al abrir.
- **Fuente:** `res/font/schibsted_grotesk_semibold.ttf`, solo en los roles Display Medium y Headline. Es la de `design/fonts/` fijada en 600 y reducida a latín. Su licencia (OFL) va en `assets/licenses/` y debe acompañar siempre a la app.
- **Navegación:** `MainScreen` (`MainActivity.kt`) guarda el destino y la subpágina de Ajustes. `FloatingNavBar` se oculta en las subpáginas.
- **Piezas comunes** (`ui/`): `ScanFrame`, `HeroScanFrame` y `CountdownFrame` (marco de la marca), `SubScreen` (página con flecha de volver), `ScreenTitle` (título con ⓘ opcional), `FocusScreen` (contexto arriba, lo principal en el centro y salidas abajo), `AppSheet` e `InfoSheet` (paneles inferiores), `WrapRow` (texto con controles que bajan de línea), `SegmentMeter` y `StepMeter`, y `rememberUndo` (snackbar "Deshacer"; el host está en `MainScreen`).
- **Ajustes** (`settings/SettingsScreen.kt`): `BlockStatus` muestra un solo estado: falta un permiso, sin tags, encendido, se apaga mañana o apagado. El panel de emergencia tiene su propio snackbar, porque el de la pantalla quedaría detrás.
- **Iconos:** vectores propios `ic_*`, de trazo. Se tiñen desde el tema.
- **Letra grande:** las filas con controles usan `WrapRow`.

## Probar
El PC tiene poca RAM: no arrancar el emulador salvo que sea imprescindible. Compilar, tests y lint aquí; lo visual y el NFC, en el teléfono.

Si hace falta el emulador: AVD `Medium_Phone_API_37.0`. Arrancarlo con `-no-snapshot`: su instantánea guardada se queda sin conexión con adb. No tiene NFC; los escaneos se prueban en el teléfono.

## Idiomas
- Android elige `values-es`, `values-pt` o `values` (inglés). `localeFilters` deja fuera los demás idiomas de las librerías. Lint falla si falta una traducción.
- Las fechas usan `appLocale()` y `rememberShortDate()` (`ui/AppLocale.kt`), nunca el idioma del teléfono directamente: puede no estar traducido.
- Portugués, siempre de Brasil: "Configurações" y no "Ajustes", "celular", "tela". "App" es masculino ("bloqueado") y los días van sin preposición ("Volta sábado"), porque cambia con el género ("na segunda", "no sábado").
