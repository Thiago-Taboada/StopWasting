# Textos del rediseño

Propuesta de `/impeccable clarify`. Se aplica a `strings.xml` cuando el rediseño pase a Compose. Solo aparecen los textos que cambian o son nuevos; el resto se queda igual.

## Glosario

Siempre la misma palabra para la misma idea:

- **tag:** nunca "tarjeta".
- **desbloqueo:** cada uso con la tag.
- **espera:** el tiempo entre desbloqueos, nunca "cooldown".
- **límite diario**
- **emergencia**

Los títulos van en minúscula salvo la primera letra.

## Cambios

| Clave | Ahora | Propuesta | Por qué |
|---|---|---|---|
| `onboarding_intro` | StopWasting necesita estos permisos para bloquear apps. Ningún dato sale de tu teléfono. | Solo sirven para bloquear apps. Ningún dato sale de tu teléfono. | El título ya dice que son permisos. |
| `permission_usage_description` | Permite saber qué app tienes abierta para bloquearla. También se usa para tus estadísticas. | Para saber qué app tienes abierta y para tus estadísticas. | Una frase. |
| `permission_overlay_description` | Permite mostrar la pantalla de bloqueo encima de una app bloqueada. | Para mostrar la pantalla de bloqueo encima de la app. | Más corto. |
| `permission_notifications_description` | Android exige una notificación permanente para mantener activo el bloqueo. | Android la exige para que el bloqueo siga activo. | El título ya dice "Notificaciones". |
| `apps_title` | Apps bloqueadas | Apps | La lista incluye apps sin bloquear; coincide con la barra de navegación. |
| `tags_title` | Tags NFC | Tags | Coincide con la barra de navegación. |
| `stats_title` | Estadísticas | Uso | Coincide con la barra de navegación. |
| `timer_title` *(nueva)* | — | Límites | Título de la pantalla. |
| `stats_week_total` | Apps bloqueadas, últimos 7 días: %1$s | Apps bloqueadas · últimos 7 días | Etiqueta; la cifra va aparte (`stats_minutes`, `stats_hours_minutes`). |
| `stats_change_more` | Respecto a los 7 días anteriores: +%1$d %% | +%1$d %% frente a los 7 días anteriores | La cifra primero. |
| `stats_change_less` | Respecto a los 7 días anteriores: −%1$d %% | −%1$d %% frente a los 7 días anteriores | La cifra primero. |
| `stats_unlocks` | Desbloqueos con tag | Desbloqueos | Las emergencias ya tienen su fila; cabe en una línea. |
| `timer_rule_hint` | Los cambios que endurecen los límites se aplican enseguida. Los que los relajan, a partir de mañana. | Endurecer se aplica ya; relajar, mañana. | Una línea; el detalle se ve en cada fila. |
| `timer_pending` | Desde mañana: desbloqueo de %1$d min, espera de %2$d min y límite diario de %3$d. | *(se elimina)* | Lo sustituye `timer_today` en cada fila. |
| `timer_today` *(nueva)* | — | Hoy: %1$s | Bajo cada ajuste con un cambio pendiente: el valor en vigor hoy. |
| `tags_id` *(nueva)* | — | ID %1$s | El UID deja de aparecer sin contexto. |
| `tags_remove_a11y` *(nueva)* | — | Eliminar %1$s | Nombre accesible del botón ("Eliminar tag principal"). |
| `tags_recovery_pending` | Podrás emparejar tags nuevas en %1$s. Si escaneas una de tus tags, se cancela. El bloqueo sigue activo mientras tanto. | Podrás emparejar tags nuevas en %1$s. Escanear una de tus tags lo cancela. | Sin la tercera frase, que repetía lo obvio. |
| `block_title` | App bloqueada | Bloqueada | Va debajo del nombre de la app. |
| `block_message` | Escanea tu tag para usarla. | Acerca tu tag | Titular de la pantalla. |
| `block_cooldown` | Podrás desbloquear en %1$s. | Siguiente desbloqueo | Titular; la cuenta atrás va en el marco. |
| `block_uses_today` | Desbloqueos hoy: %1$d de %2$d | %1$d de %2$d desbloqueos hoy | La cifra primero, como en el medidor. |
| `emergency_intro` | Una vez al día, aparte de tus desbloqueos normales. Da 5 minutos y después empieza la espera normal. | 5 minutos de uso, una vez al día. No gasta desbloqueos y después empieza la espera. | Lo que da primero, después las condiciones. |
| `emergency_used_today` | Ya has usado el desbloqueo de emergencia hoy. | Ya la usaste hoy. Vuelve a estar disponible mañana. | Dice cuándo vuelve. |
| `emergency_wait_hint` | Mantén esta pantalla abierta. Si sales o la apagas, el contador vuelve a empezar. | Si sales o apagas la pantalla, vuelve a empezar. | Una frase. |
| `emergency_type_hint` | Escribe este texto. Los espacios no cuentan y no se puede pegar. | Escribe cada bloque. No se puede pegar. | Ahora se escribe por bloques. |
| `emergency_block` *(nueva)* | — | Bloque %1$d de %2$d | Progreso de la emergencia por texto. |
| `nav_apps`, `nav_tags`, `nav_limits`, `nav_stats` | `tab_apps`… | Apps · Tags · Límites · Uso | Renombrar las claves `tab_*`, que ya no son pestañas. |
| `timer_minus`, `timer_plus` | − · + | *(se eliminan)* | Ahora son iconos; `timer_decrease` y `timer_increase` quedan como nombre accesible. |

## Primer uso y pantallas vacías (onboard)

Textos nuevos:

| Clave | Texto |
|---|---|
| `welcome_title` | Tu tag es la llave |
| `welcome_body` | Las apps que elijas solo se abren escaneando una tag NFC. Si la dejas lejos, tendrás que levantarte a por ella. |
| `welcome_time` | Configurarlo lleva unos 2 minutos. |
| `welcome_start` | Empezar |
| `onboarding_step` | Paso %1$d de %2$d |
| `onboarding_continue` | Continuar |
| `first_tag_title` | Empareja tu tag |
| `first_tag_hint` | Acércala a la parte trasera del teléfono. |
| `first_tag_spare` | Más adelante podrás añadir una de repuesto. |
| `first_tag_skip` | Ahora no |
| `first_apps_title` | Elige qué bloquear |
| `first_apps_confirm` | Bloquear %1$d apps (plural: "Bloquear 1 app") |
| `first_done_title` | Guarda la tag lejos |
| `first_done_body` | En otra habitación. Cuando abras una app bloqueada, te la pedirá. |
| `first_done_finish` | Hecho |
| `tags_empty_title` | Sin tags |
| `tags_empty` | Sin una tag emparejada no puedes desbloquear tus apps. *(sustituye a "Aún no hay ninguna tag emparejada.")* |
| `tags_empty_action` | Emparejar tag |
| `stats_empty_title` | Aún no hay datos |
| `stats_no_usage` | Aparecerán cuando uses tus apps bloqueadas. *(sustituye al texto actual)* |
| `block_limit_title` | Sin desbloqueos hoy *(sustituye a `block_limit_reached`)* |
| `block_limit_body` | Vuelven mañana. |
| `block_emergency_used` | Emergencia usada hoy |

## Robustez (harden)

| Clave | Texto |
|---|---|
| `apps_search` | Buscar apps |
| `apps_blocked_section` | Bloqueadas |
| `apps_all_section` | Todas |
| `block_nfc_title` | Activa el NFC *(sustituye a `nfc_disabled` en la pantalla de bloqueo)* |
| `block_nfc_body` | Sin NFC no se puede leer la tag. |
| `nfc_open_settings` | Activar NFC *(sin cambios)* |
