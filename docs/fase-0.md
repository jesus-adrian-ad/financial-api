# Financial API · Checklist de la fase 0

El objetivo de esta fase es acordar el comportamiento esperado de la API y cómo evaluarlo. Las decisiones de diseño e implementación quedan abiertas.

## Cómo usar el checklist

- **Definido** indica que has documentado el alcance, los resultados esperados y los escenarios de comprobación de los tres criterios. Marca esta casilla durante la planificación.
- **Verificado** indica que has comprobado el criterio y registrado el resultado. Marca las casillas CA-1 a CA-3 únicamente cuando tengas evidencia.
- Cuando un criterio mencione un límite o plazo acordado, fija el valor, la unidad y las condiciones de medición antes de marcar el requisito como definido.
- Si un criterio depende de una función futura, identifica la entrega en la que lo comprobarás. Si no aplica, registra el motivo y cuándo revisarás esa decisión.

| Momento de revisión | Requisitos | Qué debe quedar resuelto |
| --- | --- | --- |
| Antes del desarrollo funcional | RNF-001 a RNF-018 | Definir los criterios y cómo comprobarlos. |
| Durante el MVP | RNF-019 a RNF-026 | Comprobar los criterios aplicables antes de cerrar el MVP. |
| Según alcance y antes de producción | RNF-027 a RNF-030 | Justificar la aplicabilidad y comprobar los criterios que correspondan. |

**Cierre de la fase 0.** Los primeros 18 requisitos están definidos. Para los 12 restantes has identificado el momento de revisión o justificado su exclusión. Las verificaciones que requieren una API en ejecución quedan pendientes hasta la entrega correspondiente.

## Antes del desarrollo funcional

### RNF-001 · Convenciones de diseño REST

- [ ] **Definido**
- [ ] **CA-1** Las convenciones permiten identificar el recurso, la acción y los parámetros de cada operación del MVP sin ambigüedad.
- [ ] **CA-2** Dos operaciones equivalentes de cuentas y categorías siguen las mismas reglas para nombrar recursos, campos y filtros.
- [ ] **CA-3** Se documenta un ejemplo conforme y otro que incumple las convenciones, con el motivo del rechazo.

**Decisión, evidencia o revisión pendiente** —

### RNF-002 · Estrategia de versionado

- [ ] **Definido**
- [ ] **CA-1** Se distingue un cambio compatible de uno incompatible mediante ejemplos de ampliación, eliminación y cambio de significado de un campo.
- [ ] **CA-2** Un consumidor que usa la versión vigente puede seguir consultando movimientos tras un cambio declarado compatible.
- [ ] **CA-3** Para retirar una versión se definen el plazo de aviso, el periodo de convivencia y la condición de fin de soporte.

**Decisión, evidencia o revisión pendiente** —

### RNF-003 · Contrato de respuestas HTTP

- [ ] **Definido**
- [ ] **CA-1** Cada operación distingue las respuestas de creación, consulta, modificación y anulación que le corresponden.
- [ ] **CA-2** El consumidor puede diferenciar una colección vacía, un recurso inexistente y una operación correcta sin contenido.
- [ ] **CA-3** Los ejemplos de éxito y error indican el estado HTTP, el contenido esperado y los campos que pueden omitirse.

**Decisión, evidencia o revisión pendiente** —

### RNF-004 · Gestión uniforme de excepciones

- [ ] **Definido**
- [ ] **CA-1** Un error de entrada, un acceso denegado y un fallo inesperado siguen la estructura común de errores, aunque ocurran en etapas distintas.
- [ ] **CA-2** El consumidor puede comunicar una referencia que permita localizar el incidente sin recibir detalles internos del sistema.
- [ ] **CA-3** Un fallo inesperado no se presenta como éxito ni expone credenciales, consultas, rutas internas o detalles de ejecución.

**Decisión, evidencia o revisión pendiente** —

### RNF-005 · Catálogo de errores de negocio

- [ ] **Definido**
- [ ] **CA-1** Cada error tiene un identificador estable, una condición que lo origina y una acción esperada del consumidor.
- [ ] **CA-2** El consumidor distingue importe inválido, categoría incompatible y cuenta archivada sin interpretar el texto del mensaje.
- [ ] **CA-3** Cambiar el idioma o la redacción de un mensaje conserva su identificador y su significado.

**Decisión, evidencia o revisión pendiente** —

### RNF-006 · Validaciones

- [ ] **Definido**
- [ ] **CA-1** Cada entrada del MVP tiene definidos los campos obligatorios, límites, formatos y combinaciones permitidas.
- [ ] **CA-2** Se especifica el resultado para un campo ausente, un valor en el límite y otro fuera del límite, incluidos los casos con varios errores.
- [ ] **CA-3** Una solicitud rechazada identifica los campos que el consumidor puede corregir y deja intactos los datos financieros.

**Decisión, evidencia o revisión pendiente** —

### RNF-007 · Trazabilidad y propagación de contexto

- [ ] **Definido**
- [ ] **CA-1** Una petición satisfactoria y otra fallida pueden localizarse individualmente a partir de la referencia recibida por el consumidor.
- [ ] **CA-2** Si una petición origina tres tareas simultáneas, se puede reconstruir su relación e identificar cuál falló.
- [ ] **CA-3** Dos peticiones concurrentes de titulares diferentes no mezclan sus eventos. La política de muestreo indica qué evidencia permanece disponible.

**Decisión, evidencia o revisión pendiente** —

### RNF-008 · Registro estructurado de eventos

- [ ] **Definido**
- [ ] **CA-1** Se pueden localizar eventos por intervalo de tiempo, operación, resultado y referencia de petición sin interpretar texto libre.
- [ ] **CA-2** Los eventos de éxito, rechazo y fallo permiten distinguir su gravedad y reconstruir el orden de lo ocurrido.
- [ ] **CA-3** Una revisión con datos ficticios identificables confirma que no aparecen contraseñas, tokens, notas privadas ni cuerpos financieros completos.

**Decisión, evidencia o revisión pendiente** —

### RNF-009 · Idempotencia

- [ ] **Definido**
- [ ] **CA-1** Se identifican las operaciones protegidas, el alcance por titular, la vigencia de la protección y el comportamiento tras su vencimiento.
- [ ] **CA-2** Dos intentos equivalentes, simultáneos o tras perder la respuesta original, producen un único efecto financiero y permiten conocer el resultado.
- [ ] **CA-3** Se especifica qué recibe el cliente si el primer intento sigue activo, si cambia los datos del reintento o si el primer intento falló antes de aplicar cambios.

**Decisión, evidencia o revisión pendiente** —

### RNF-010 · Autenticación y autorización

- [ ] **Definido**
- [ ] **CA-1** Cada operación indica qué actor puede ejecutarla. Se distingue el acceso público de las acciones que requieren una sesión vigente.
- [ ] **CA-2** Una sesión ausente, inválida o vencida no permite leer ni alterar recursos protegidos.
- [ ] **CA-3** Luis no puede consultar, listar, modificar, anular ni asociar a sus movimientos recursos de Ana, aunque conozca sus identificadores.

**Decisión, evidencia o revisión pendiente** —

### RNF-011 · Protección de datos sensibles

- [ ] **Definido**
- [ ] **CA-1** Se identifica qué información puede aparecer en respuestas, registros, auditorías y exportaciones, quién puede verla y durante cuánto tiempo.
- [ ] **CA-2** Se comprueba con valores ficticios que ningún canal revela información fuera de lo autorizado para su destinatario.
- [ ] **CA-3** Consultar un identificador ajeno no permite confirmar si el recurso existe. La respuesta es indistinguible de la de un recurso inexistente.

**Decisión, evidencia o revisión pendiente** —

### RNF-012 · Auditoría

- [ ] **Definido**
- [ ] **CA-1** Se enumeran las acciones auditables, los perfiles autorizados para consultarlas y el periodo de conservación.
- [ ] **CA-2** Para un gasto creado, corregido y anulado se puede reconstruir quién actuó, cuándo, sobre qué recurso, qué cambió y con qué resultado.
- [ ] **CA-3** Un intento rechazado no figura como cambio aplicado. Un titular sin permiso no puede alterar ni eliminar la evidencia.

**Decisión, evidencia o revisión pendiente** —

### RNF-013 · Concurrencia y transacciones

- [ ] **Definido**
- [ ] **CA-1** Se define el resultado que debe observar cada usuario cuando dos dispositivos modifican simultáneamente el mismo movimiento.
- [ ] **CA-2** Dos anulaciones concurrentes de un gasto de 20,00 restituyen exactamente 20,00 en total y solo una se comunica como nueva anulación.
- [ ] **CA-3** Si un traspaso falla antes de completarse, ninguna cuenta cambia. Si se completa, la suma de ambos saldos se conserva.

**Decisión, evidencia o revisión pendiente** —

### RNF-014 · Tratamiento de dinero

- [ ] **Definido**
- [ ] **CA-1** Se definen monedas admitidas, precisión, límites, reglas de signo y tratamiento de decimales excedentes por operación.
- [ ] **CA-2** Diez gastos de 0,10 reducen el saldo exactamente en 1,00. Corregir o anular uno de ellos produce la variación exacta esperada.
- [ ] **CA-3** El saldo inicial no cuenta como ingreso. Un traspaso propio no modifica el neto mensual y las operaciones anuladas quedan excluidas.

**Decisión, evidencia o revisión pendiente** —

### RNF-015 · Tratamiento de fechas

- [ ] **Definido**
- [ ] **CA-1** Se distingue la fecha contable del instante de registro y se define qué calendario determina el día y el mes de negocio.
- [ ] **CA-2** Un gasto en el límite entre dos meses pertenece a un único periodo, incluso cuando la fecha local difiere de la fecha de referencia.
- [ ] **CA-3** Se especifican resultados para fecha futura, 29 de febrero y recurrencia del día 31 en un mes corto y en el mes posterior.

**Decisión, evidencia o revisión pendiente** —

### RNF-016 · Gestión de configuraciones

- [ ] **Definido**
- [ ] **CA-1** Cada entorno tiene identificados los valores obligatorios, sus límites, los valores predeterminados y cuáles son confidenciales.
- [ ] **CA-2** Si falta un valor indispensable, el servicio no acepta operaciones y el diagnóstico identifica la causa sin revelar secretos.
- [ ] **CA-3** Una ejecución de prueba no puede consultar ni alterar datos reales. Una persona distinta del autor puede reproducir el arranque con la documentación.

**Decisión, evidencia o revisión pendiente** —

### RNF-017 · Migraciones de base de datos

- [ ] **Definido**
- [ ] **CA-1** Se puede preparar un entorno vacío y alcanzar el estado esperado sin ajustes manuales no documentados.
- [ ] **CA-2** Actualizar desde la versión anterior conserva titulares, relaciones, saldos y totales históricos de un conjunto de datos conocido.
- [ ] **CA-3** Se define cómo detectar una actualización incompleta y comprobar la recuperación. Repetir el arranque no duplica ni pierde datos.

**Decisión, evidencia o revisión pendiente** —

### RNF-018 · Estrategia de pruebas

- [ ] **Definido**
- [ ] **CA-1** Cada caso del MVP tiene escenarios de éxito, rechazo y aislamiento, o una justificación cuando alguno no aplica.
- [ ] **CA-2** Cada escenario indica datos iniciales, acción, resultado visible y estado final esperado. Se incluyen concurrencia, límites y fallos parciales donde correspondan.
- [ ] **CA-3** Se define qué resultados impiden una entrega y qué evidencia permite a otra persona repetir una prueba e identificar el requisito afectado.

**Decisión, evidencia o revisión pendiente** —

## Durante el MVP

### RNF-019 · Paginación, filtros y ordenamiento

- [ ] **Definido**
- [ ] **CA-1** Cada listado define filtros admitidos, orden predeterminado, desempate, tamaño máximo y respuesta ante parámetros inválidos.
- [ ] **CA-2** Con datos sin cambios y fechas repetidas, recorrer todas las páginas devuelve cada registro autorizado una sola vez.
- [ ] **CA-3** Los filtros combinados respetan los límites de fecha y el titular. Una página sin resultados conserva el total correcto de coincidencias.

**Decisión, evidencia o revisión pendiente** —

### RNF-020 · Documentación del contrato de la API

- [ ] **Definido**
- [ ] **CA-1** Todas las operaciones entregadas incluyen propósito, acceso, entradas, restricciones, respuestas y errores previstos.
- [ ] **CA-2** Una persona que solo consulte la documentación puede completar el registro de un gasto y corregir una petición inválida con datos ficticios.
- [ ] **CA-3** Los ejemplos accesibles al consumidor coinciden con el comportamiento observado y no contienen datos reales ni secretos.

**Decisión, evidencia o revisión pendiente** —

### RNF-021 · Comprobaciones de salud

- [ ] **Definido**
- [ ] **CA-1** Se distinguen un servicio en ejecución, uno preparado para aceptar operaciones y uno temporalmente indisponible.
- [ ] **CA-2** Al perder una dependencia imprescindible, el servicio deja de indicar disponibilidad dentro del tiempo acordado y refleja la recuperación al restablecerse.
- [ ] **CA-3** La consulta pública de estado, si existe, no revela credenciales, nombres internos ni detalles de infraestructura.

**Decisión, evidencia o revisión pendiente** —

### RNF-022 · Métricas

- [ ] **Definido**
- [ ] **CA-1** Para un periodo y operación se pueden consultar volumen, tiempos de respuesta y proporción de éxitos, rechazos y fallos.
- [ ] **CA-2** Una ejecución controlada con cantidades conocidas permite reconciliar los totales observados con las peticiones realizadas.
- [ ] **CA-3** Se define qué desviaciones requieren atención y durante cuánto tiempo. Las métricas no permiten identificar titulares ni transacciones individuales.

**Decisión, evidencia o revisión pendiente** —

### RNF-023 · Límites de peticiones

- [ ] **Definido**
- [ ] **CA-1** Se documentan las operaciones protegidas, la unidad de consumo, el alcance, el límite, la ventana temporal y la condición de recuperación.
- [ ] **CA-2** Una prueba en el límite y otra que lo supera confirman cuándo se rechaza una solicitud y cómo sabe el consumidor cuándo reintentar.
- [ ] **CA-3** Una petición limitada no altera datos. Agotar la cuota individual de Ana no consume la cuota individual de Luis.

**Decisión, evidencia o revisión pendiente** —

### RNF-024 · Calidad de código automatizada

- [ ] **Definido**
- [ ] **CA-1** Se definen las reglas evaluables, los umbrales, la gravedad de los hallazgos y las condiciones que impiden aceptar un cambio.
- [ ] **CA-2** Un cambio de prueba que infringe una regla obligatoria produce un resultado fallido e identifica la regla y la ubicación afectadas.
- [ ] **CA-3** Al corregir la infracción desaparece el hallazgo. Toda excepción aceptada tiene motivo, responsable y fecha de revisión.

**Decisión, evidencia o revisión pendiente** —

### RNF-025 · Integración continua

- [ ] **Definido**
- [ ] **CA-1** Cada cambio propuesto para integración tiene un resultado de verificación atribuible a su revisión exacta.
- [ ] **CA-2** Un fallo deliberado en una comprobación obligatoria impide dar el cambio por válido y deja evidencia de la causa.
- [ ] **CA-3** Una revisión posterior requiere su propio resultado. El éxito de una revisión anterior no acredita la nueva.

**Decisión, evidencia o revisión pendiente** —

### RNF-026 · Apagado controlado

- [ ] **Definido**
- [ ] **CA-1** Se define el plazo máximo de cierre y qué ocurre con solicitudes nuevas, activas y pendientes cuando comienza el apagado.
- [ ] **CA-2** Una operación iniciada justo antes del cierre se completa una sola vez o queda sin efecto. Nunca deja cambios financieros parciales.
- [ ] **CA-3** Tras reiniciar, se puede determinar el resultado de la operación y reintentar las solicitudes protegidas sin duplicar sus efectos.

**Decisión, evidencia o revisión pendiente** —

## Según alcance y antes de producción

### RNF-027 · Resiliencia ante dependencias externas

- [ ] **Definido**
- [ ] **CA-1** Por cada dependencia se identifica qué funciones afecta su caída, cuánto puede esperar el consumidor y qué resultado debe recibir.
- [ ] **CA-2** Ante lentitud o indisponibilidad, las funciones independientes siguen cumpliendo sus objetivos y las afectadas responden dentro del límite acordado.
- [ ] **CA-3** Al recuperarse la dependencia no se duplican operaciones ni se comunican éxitos sin confirmar.

**Decisión, evidencia o revisión pendiente** —

### RNF-028 · Estrategia de caché y vigencia de los datos

- [ ] **Definido**
- [ ] **CA-1** Se identifica qué consultas admiten datos desactualizados, cuánto tiempo y cuáles deben reflejar el último cambio confirmado.
- [ ] **CA-2** Tras crear, corregir o anular un gasto, saldo, listado y resumen reflejan el cambio dentro del plazo acordado para cada consulta.
- [ ] **CA-3** Consultas equivalentes de dos titulares nunca intercambian resultados, incluso cuando se realizan de forma consecutiva o simultánea.

**Decisión, evidencia o revisión pendiente** —

### RNF-029 · Pruebas de rendimiento

- [ ] **Definido**
- [ ] **CA-1** Se fijan volumen de datos, mezcla de operaciones, concurrencia, duración, entorno y límites de latencia y errores antes de medir.
- [ ] **CA-2** Se comparan los resultados por operación con los objetivos definidos, incluidos los percentiles elegidos y la tasa de fallos.
- [ ] **CA-3** Tras la carga, se reconcilian saldos, movimientos y anulaciones con los resultados esperados. Se documenta cualquier discrepancia.

**Decisión, evidencia o revisión pendiente** —

### RNF-030 · Recuperación ante desastres

- [ ] **Definido**
- [ ] **CA-1** Se acuerdan el tiempo máximo de recuperación, la pérdida máxima de datos admisible y el responsable de declarar el servicio recuperado.
- [ ] **CA-2** Un ejercicio de pérdida de datos en un entorno aislado permite medir ambos límites y comparar los valores reales con los acordados.
- [ ] **CA-3** Antes de aceptar la recuperación se comprueban saldos, historial, relaciones entre recursos y aislamiento entre titulares.

**Decisión, evidencia o revisión pendiente** —
