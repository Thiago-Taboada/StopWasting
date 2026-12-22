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
| `permission_notifications_description` | Android exige una notificación permanente para mantener activo el bloqueo. | Para avisarte y mostrar los usos que te quedan hoy. | El bloqueo funciona sin ella; el texto anterior no era exacto. |
| `apps_title` | Apps bloqueadas | Apps | La lista incluye apps sin bloquear; coincide con la barra de navegación. |
| `tags_title` | Tags NFC | Tags | Coincide con la barra de navegación. |
| `stats_title` | Estadísticas | Uso | Coincide con la barra de navegación. |
| `timer_title` *(nueva)* | — | Límites | Título de la pantalla. |
| `stats_week_total` | Apps bloqueadas, últimos 7 días: %1$s | Apps bloqueadas · últimos 7 días | Etiqueta; la cifra va aparte (`stats_minutes`, `stats_hours_minutes`). |
| `stats_change_more` | Respecto a los 7 días anteriores: +%1$d %% | +%1$d %% frente a los 7 días anteriores | La cifra primero. |
| `stats_change_less` | Respecto a los 7 días anteriores: −%1$d %% | −%1$d %% frente a los 7 días anteriores | La cifra primero. |
| `stats_unlocks` | Desbloqueos con tag | Desbloqueos | Las emergencias ya tienen su fila; cabe en una línea. |
| `timer_pending` | Desde mañana: desbloqueo de %1$d min, espera de %2$d min y límite diario de %3$d. | *(se elimina)* | Lo sustituye `timer_today` en cada fila. |
| `timer_today` *(nueva)* | — | Hoy: %1$s | Bajo cada ajuste con un cambio pendiente: el valor en vigor hoy. |
| `tags_id` *(nueva)* | — | ID %1$s | El UID deja de aparecer sin contexto. |
| `tags_remove_a11y` *(nueva)* | — | Eliminar %1$s | Nombre accesible del botón ("Eliminar tag principal"). |
| `block_title` | App bloqueada | Bloqueada | Va debajo del nombre de la app. |
| `block_message` | Escanea tu tag para usarla. | Acerca tu tag | Titular de la pantalla. |
| `block_cooldown` | Podrás desbloquear en %1$s. | Siguiente desbloqueo | Titular; la cuenta atrás va en el marco. |
| `block_uses_today` | Desbloqueos hoy: %1$d de %2$d | %1$d de %2$d desbloqueos hoy | La cifra primero, como en el medidor. |
| `emergency_used_today` | Ya has usado el desbloqueo de emergencia hoy. | Ya la usaste hoy. Vuelve a estar disponible mañana. | Dice cuándo vuelve. |
| `emergency_wait_hint` | Mantén esta pantalla abierta. Si sales o la apagas, el contador vuelve a empezar. | Si sales o apagas la pantalla, vuelve a empezar. | Una frase. |
| `emergency_block` *(nueva)* | — | Bloque %1$d de %2$d | Progreso de la emergencia por texto. |
| `nav_apps`, `nav_tags`, `nav_limits`, `nav_stats` | `tab_apps`… | Apps · Tags · Límites · Uso | Renombrar las claves `tab_*`, que ya no son pestañas. |
| `timer_minus`, `timer_plus` | − · + | *(se eliminan)* | Ahora son iconos; `timer_decrease` y `timer_increase` quedan como nombre accesible. |

## Primer uso y pantallas vacías (onboard)

Textos nuevos:

| Clave | Texto |
|---|---|
| `welcome_title` | Tu tag es la llave |
| `welcome_body` | Las apps que elijas solo se abren escaneando una tag NFC. Si la dejas lejos, tendrás que levantarte a por ella. |
| `welcome_start` | Empezar |
| `onboarding_step` | Paso %1$d de %2$d |
| `onboarding_continue` | Continuar |
| `first_tag_title` | Empareja tu tag |
| `first_tag_hint` | Acércala a la parte trasera del teléfono. |
| `first_tag_skip` | Ahora no |
| `first_apps_title` | Elige qué bloquear |
| `first_apps_confirm` | Bloquear %1$d apps (plural: "Bloquear 1 app") |
| `first_done_title` | Guarda la tag lejos |
| `first_done_body` | En otra habitación. Cuando abras una app bloqueada, te la pedirá. |
| `first_done_finish` | Hecho |
| `tags_empty_title` | Sin tags |
| `tags_empty` | El bloqueo empieza cuando emparejas una tag. *(sustituye a "Aún no hay ninguna tag emparejada.")* |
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
| `nfc_open_settings` | Activar NFC *(sin cambios)* |

## Menos texto a la vista (distill)

| Clave | Texto |
|---|---|
| `timer_rule_hint` | *(se elimina; lo sustituye el panel de Límites)* |
| `emergency_type_hint` | *(se elimina)* |
| `emergency_no_paste` *(nueva)* | No se puede pegar. *(solo al intentarlo, bajo el campo)* |
| `emergency_intro` | 5 min · 1 vez al día |
| `info_open_a11y` *(nueva)* | Información sobre %1$s |
| `info_close` *(nueva)* | Entendido |

Paneles de información, todos nuevos:

| Panel | Título | Puntos |
|---|---|---|
| Tags | ¿Qué hacer si pierdes una tag? | **Si te queda la otra.** Elimina la perdida y añade una nueva. Para confirmarlo, tendrás que escanear la que te queda. · **Si no te queda ninguna.** Pulsa «He perdido mis tags». Durante 24 horas tus apps siguen bloqueadas. Después, confirma la pérdida: se liberarán y podrás emparejar otras. |
| Límites | Cuándo se aplican los cambios | **Más estrictos: al momento.** Por ejemplo, bajar de 6 a 4 desbloqueos al día. · **Más permisivos: al día siguiente.** Por ejemplo, subir de 6 a 8 desbloqueos al día. Así no puedes darte más tiempo en pleno impulso. |
| Emergencia | Cómo funciona | **No gasta desbloqueos:** Sirve aunque no te queden o estés en espera. · **Después toca esperar:** Al terminar empieza la espera normal. |

`block_no_tags` *(se elimina)*: sin tags no hay bloqueo, así que ese mensaje no llega a mostrarse.

## Sustituir la última tag

| Clave | Texto |
|---|---|
| `tags_replace` *(nueva)* | Sustituir |
| `tags_replace_a11y` *(nueva)* | Sustituir %1$s |
| `tags_prompt_replace_auth` *(nueva)* | Escanea la tag que vas a sustituir. |

Para la segunda parte sirve `tags_prompt_new`.

## Escaneo y pérdida de tags

| Clave | Texto |
|---|---|
| `tags_scan_title_add` | Añadir tag |
| `tags_scan_title_replace` | Sustituir tag |
| `tags_scan_title_remove` | Eliminar %1$s *("Eliminar tag de repuesto")* |
| `tags_prompt_new` | Ahora acerca la tag nueva. *(con otra ya emparejada)* · Acerca la tag a la parte trasera del teléfono. *(la primera)* |
| `tags_prompt_remove` | Escanea una de tus dos tags para confirmarlo. |
| `tags_nfc_off` | Activa el NFC para escanear la tag. |
| `tags_lost_confirm_title` | ¿Has perdido tus tags? |
| `tags_lost_confirm_body` | Empezará una cuenta atrás de 24 horas. Hasta que termine, tus apps siguen bloqueadas. |
| `tags_lost_confirm_action` | Empezar las 24 horas |
| `tags_lost_title` | Tags perdidas |
| `tags_recovery_pending` | Si encuentras una, escanéala y se cancela. |
| `tags_lost_ready_title` | Han pasado 24 horas |
| `tags_recovery_ready` | Al confirmar, tus apps quedan libres hasta que emparejes otra tag. |
| `tags_recovery_finish` | Confirmar la pérdida |
| `tags_lost_found` | Tag encontrada. La cuenta atrás se ha cancelado. |

Sin cambios: `tags_prompt_auth` (primer paso de añadir), `tags_error_not_paired` y `tags_error_already_paired`.

## Ajustes (shape)

La barra pasa a ser Apps · Tags · Uso · Ajustes: `nav_limits` se sustituye por `nav_settings` ("Ajustes").

| Clave | Texto |
|---|---|
| `settings_title` | Ajustes |
| `settings_block_on` / `_off` / `_broken` | Bloqueo activo / Bloqueo apagado / El bloqueo no funciona |
| `settings_apps_count` | %1$d apps *(plural)* |
| `settings_off_pending_day` / `_until` | Se apaga mañana, solo por un día / Se apaga mañana |
| `settings_back_on` | Vuelve el %1$s *(día de la semana)* |
| `settings_missing_permission` | Falta el %1$s *("acceso de uso")* |
| `settings_section_block` / `_app` | Bloqueo / Aplicación |
| `settings_limits_summary` | %1$d al día · %2$d min · espera de %3$d min |
| `settings_emergency` | Emergencia |
| `settings_emergency_both` | Esperar o escribir |
| `settings_emergency_last` | Siempre queda al menos uno |
| `settings_from_tomorrow` | Desde mañana |
| `settings_notice` / `_value` | Avisar antes de que acabe / 1 minuto antes |
| `settings_theme` | Tema: Sistema, Claro, Oscuro |
| `settings_permissions` | Permisos: Todo concedido / Falta uno / Faltan %1$d |
| `settings_privacy` | Ningún dato sale de tu teléfono. |
| `settings_off_title` | ¿Apagar el bloqueo? |
| `settings_off_body` | Hoy sigue activo. Se apagará mañana. |
| `settings_off_day` / `_detail` | Solo mañana / El %1$s vuelve solo. |
| `settings_off_until` | Hasta que lo encienda |
| `settings_off_keep` / `_confirm` | Mantener encendido / Apagar mañana |
| `permission_battery_title` | Batería sin restricciones |
| `permission_battery_description` | Recomendado: algunos teléfonos cierran el bloqueo para ahorrar batería. |
| `apps_blocked_until_tomorrow` | Bloqueada hasta mañana |
| `notice_one_minute` | Queda 1 minuto *(título de la notificación; el texto es el nombre de la app)* |

## Uso (shape)

Sustituye a `stats_week_total`, `stats_change_*`, `stats_activity`, `stats_this_week`, `stats_last_week`, `stats_blocked_attempts`, `stats_unlocks` y `stats_emergencies`.

| Clave | Texto |
|---|---|
| `stats_period_week` / `_month` | Semana / Mes |
| `stats_average` | Media al día en apps bloqueadas |
| `stats_less` / `stats_more` / `stats_same` | %1$s menos que %2$s / %1$s más que %2$s / Igual que %2$s |
| `stats_previous_week` / `_month` | la semana anterior / el mes anterior |
| `stats_no_comparison` | La comparación llegará con la segunda semana. |
| `stats_average_line` | media |
| `stats_today` | Hoy |
| `stats_resisted` | Resististe %1$d de %2$d veces *(plural)* |
| `stats_resisted_previous` | %1$d de %2$d %3$s |
| `stats_unlocked_tag` / `_both` | Las otras %1$d, con la tag. / Las otras %1$d: %2$d con la tag y %3$d por emergencia. *(singular: "La otra, con la tag.")* |
| `stats_apps` | Por app, media al día |
| `stats_hours` | Cuándo lo intentas |
| `stats_hours_peak` | Sobre todo de %1$d a %2$d h |
| `stats_hours_range` / `_count` | De %1$d a %2$d h / %1$d intentos *(plural)* |

## Deshacer y Ajustes sin tags

| Clave | Texto |
|---|---|
| `undo` | Deshacer |
| `undo_app_blocked` | %1$s bloqueada |
| `undo_method_removed` | Método quitado |
| `undo_block_on` | Bloqueo encendido |
| `settings_no_tags` / `_detail` | Aún no se bloquea nada / Falta emparejar una tag |

`apps_no_results` *(nueva)*: "Ninguna app con ese nombre."

Añadidos al programar Ajustes: `settings_off_until_detail` "Hasta que lo enciendas" (bloqueo apagado sin fecha), `service_notification_off` "En pausa", `service_notification_uses` "Quedan 3 usos hoy", `service_notification_none` "No quedan usos hoy" y `notice_channel_name` "Aviso antes de que acabe".

## Modo estricto (paso 6)

| Clave | Texto |
|---|---|
| `strict_title` | Modo estricto |
| `strict_on` / `strict_off` | Activado / Apagado |
| `strict_switch` | Penalizar trampas |
| `strict_switch_detail` | Si haces trampa, tendrás 1 desbloqueo menos al día siguiente |
| `strict_off_tomorrow` | Se apaga mañana |
| `undo_strict_on` | Modo estricto activado |
| `strict_log` | Últimos 30 días |
| `strict_log_empty` | Ninguna trampa. |
| `strict_force_stop` | Detención forzada |
| `strict_permission` | Permiso retirado |
| `strict_clock` | Hora adelantada |
| `strict_no_penalty` | Sin penalización |
| `strict_info_title` | Qué cuenta como trampa |
| `strict_info_*` | Quitar un permiso necesario. · Forzar la detención de la app. · Adelantar la hora. |
| `strict_info_limit` | Cada trampa resta 1 desbloqueo al día siguiente: 3 como mucho, y siempre te queda 1. |
| `block_penalty_*` | 1 menos: forzaste la detención · 1 menos: quitaste un permiso · 1 menos: adelantaste la hora |
| `block_penalty_many` | %1$d menos por trampas |

## Fuera de casa (paso 7)

| Clave | Texto |
|---|---|
| `away_title` | Fuera de casa |
| `away_off` / `away_count` | Apagado / 2 apps libres (plural) |
| `away_intro` | Abre algunas apps sin la tag cuando estés lejos de casa. |
| `away_set_home` | Estoy en casa |
| `away_permission_title` | Guardar tu casa |
| `away_permission_body` | StopWasting usa tu ubicación para guardar este punto y saber después si estás lejos. No sale del teléfono. |
| `away_permission_choice` | Elige "Precisa" y "Mientras se usa la app". |
| `away_home_saved` | Casa guardada |
| `away_change` | Cambiar |
| `away_change_title` | Cambiar tu casa |
| `away_change_body` | El nuevo sitio cuenta desde mañana. |
| `away_forget` | Olvidar mi casa |
| `away_searching` | Buscando tu ubicación… |
| `away_change_tomorrow` | Cambia mañana |
| `away_no_permission` / `away_location_off` | Falta el permiso de ubicación. / La ubicación del teléfono está apagada. |
| `away_not_found` | No se encuentra tu ubicación. Prueba cerca de una ventana. |
| `away_apps` | Libres fuera de casa |
| `undo_away_app` | %1$s bloqueada fuera |
| `away_info_*` | Lejos de casa: A más de 150 m, las apps que elijas se abren sin la tag. · Si no se puede comprobar: Siguen bloqueadas. · Tu ubicación: Solo se consulta al abrir una de esas apps y no sale del teléfono. |
| `block_checking` | Comprobando si estás fuera de casa… |
| `block_location_off` | Bloqueada · Ubicación apagada |
