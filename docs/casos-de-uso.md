# Gestor de finanzas personales

El titular registra sus ingresos y gastos en cuentas propias, comprueba cuánto dinero tiene hoy y compara lo que ganó y gastó cada mes. La aplicación representa operaciones declaradas por el usuario. No inicia pagos ni consulta bancos.

## Mapa de casos de uso

Cada código CU identifica un caso de uso. Las rutas se añaden a `/api/v1`. Un visitante puede registrarse e iniciar sesión. Las demás operaciones requieren una sesión del titular.

| Actor | Casos | Función |
| --- | --- | --- |
| Ambos | 01 a 03 | [Acceso y perfil](#acceso-y-perfil) |
| Titular | 04 a 06 | [Cuentas y saldos](#cuentas-y-saldos) |
| Titular | 07 a 09 | [Categorías de ingresos y gastos](#categorías-de-ingresos-y-gastos) |
| Titular | 10 a 12 | [Registro y consulta de movimientos](#registro-y-consulta-de-movimientos) |
| Titular | 13 a 15 | [Correcciones y cierre mensual](#correcciones-y-cierre-mensual) |
| Titular | 16 a 18 | [Transferencias internas](#transferencias-internas) |
| Titular | 19 a 21 | [Presupuestos mensuales](#presupuestos-mensuales) |
| Titular | 22 a 24 | [Análisis y exportación](#análisis-y-exportación) |
| Titular | 25 a 27 | [Movimientos recurrentes](#movimientos-recurrentes) |
| Titular | 28 a 30 | [Importación controlada de CSV](#importación-controlada-de-csv) |
| Titular | 31 a 33 | [Metas de ahorro](#metas-de-ahorro) |
| Titular | 34 a 36 | [Aportes a metas de ahorro](#aportes-a-metas-de-ahorro) |
| Dos titulares | 01 a 36 | [Pruebas integradas de aceptación](#pruebas-integradas-de-aceptación) |

## Cómo leer una ficha

La entrada indica quién actúa, qué debe existir y qué campos enviar. El resultado describe el cambio observable y el código HTTP. La última línea aporta una prueba alternativa. Aplica también las [reglas comunes](#reglas-comunes-del-contrato) a todos los casos.

Los ejemplos usan datos ficticios. Los importes, monedas admitidas, límites y plazos son supuestos funcionales propuestos para esta aplicación.

## Reglas comunes del contrato

**Acceso.** El servidor identifica al titular con `Authorization: Bearer <token>`. La sesión caduca a los 1.800 segundos. Para volver a entrar se usa CU-02. El cliente descarta el token al salir. Limita el acceso a cinco intentos fallidos por correo e IP en 15 minutos.

**Propiedad.** Usa UUID para los identificadores. Comprueba la propiedad también en filtros y referencias. Un id ajeno o inexistente devuelve 404. Sin sesión válida, responde 401. Solo el servidor establece el titular.

**Dinero.** Cada perfil usa EUR, USD o MXN. Los importes viajan como texto con punto y dos decimales. Admite hasta 16 dígitos enteros de entrada. Los importes de operaciones son positivos y el tipo decide el signo. Se permiten saldos negativos.

**Cálculos.** El saldo es apertura más ingresos menos gastos, más traspasos recibidos menos enviados. El neto mensual es ingresos menos gastos. Solo cuentan registros vigentes. Archivar una cuenta o categoría conserva sus cifras históricas.

**Calendario.** Usa fechas AAAA-MM-DD y meses AAAA-MM según UTC. Los intervalos incluyen ambos extremos. Un límite omitido deja ese extremo abierto. Los movimientos reales, aportes y traspasos no admiten fechas futuras.

**Texto.** Recorta espacios exteriores y compara sin distinguir mayúsculas. Reserva los nombres archivados. Admite de 1 a 80 caracteres por nombre y hasta 250 por nota. Las claves de acceso tienen entre 12 y 128 caracteres.

**Listados.** Usa `page=0` y `size=20` por defecto, con size entre 1 y 100. Ordena las páginas por fecha e id descendentes. Devuelve items, total, page y size. Las listas sin paginación devuelven un arreglo.

**Cambios.** Envía JSON salvo en el CSV. PATCH exige al menos un campo admitido, sin valores nulos. Un 204 no lleva cuerpo. Para CU-16 y CU-34, guarda el resultado de la clave UUID durante 24 horas por titular, método y ruta concreta.

**Errores.** Devuelve `application/problem+json` con status, code, detail y field opcional. Usa 400 por formato inválido, campos extra o ausentes, 409 por conflicto y 422 por valor de negocio inadmisible. Una operación fallida no cambia cifras.

```json
{"status":422,"code":"INVALID_AMOUNT","detail":"El importe debe ser positivo.","field":"amount"}
```

## Acceso y perfil

### CU-01 — Crear el perfil

`POST /auth/register`

**Entrada** Visitante con correo disponible. Envía email, password y currency (EUR, USD o MXN).

**201** Normaliza el correo, protege la contraseña y crea un perfil con moneda fija. Devuelve id, email y currency.

**Prueba** 409 si el correo ya existe. Repetirlo con mayúsculas no crea un segundo perfil.

### CU-02 — Iniciar sesión

`POST /auth/login`

**Entrada** Visitante registrado. Envía email y password.

**200** Comprueba las credenciales y emite un token Bearer válido durante 30 minutos. Devuelve accessToken y expiresIn en segundos.

**Prueba** 401 con el mismo mensaje para usuario desconocido y clave incorrecta. 429 si supera el límite de intentos.

### CU-03 — Consultar el perfil

`GET /me`

**Entrada** Titular con token vigente. No necesita enviar el identificador de usuario.

**200** Resuelve el titular del token y devuelve su id, correo y moneda. La interfaz usa esa moneda para mostrar los importes.

**Prueba** 401 al expirar el token. El perfil nunca incluye la contraseña, su hash ni datos de sesión.

#### Ejemplo de comprobación

Usa ana@example.com para CU-01 y CU-02. Copia accessToken y llama a `GET /api/v1/me` con ese valor como Bearer. El id devuelto debe coincidir con el del registro.

## Cuentas y saldos

### CU-04 — Abrir una cuenta

`POST /accounts`

**Entrada** Titular autenticado. Envía name y openingBalance, que admite cero o valores negativos.

**201** Crea una cuenta activa en la moneda del perfil. El saldo coincide con la apertura hasta que haya movimientos.

**Prueba** 409 si el nombre ya existe para ese titular. Una apertura de 100.00 deja los ingresos en cero.

### CU-05 — Ver los saldos

`GET /accounts`

**Entrada** Titular autenticado. Usa `includeArchived=true` para incluir cuentas archivadas.

**200** Calcula el saldo actual de cada cuenta y ordena por nombre e id. Por defecto solo muestra las activas.

**Prueba** 400 si el filtro no es booleano. Un perfil nuevo recibe una lista vacía. Cada saldo incluye solo operaciones propias.

### CU-06 — Renombrar o archivar una cuenta

`PATCH /accounts/{id}`

**Entrada** Cuenta propia. Envía name, archived o ambos. Usa false para reactivar.

**200** Actualiza los campos indicados. Para archivar exige saldo cero y ausencia de reglas activas. Conserva el historial.

**Prueba** 409 por saldo pendiente, regla activa o nombre ocupado. 404 si el id es ajeno. Reactivar recupera la misma cuenta.

#### Ejemplo de comprobación

Crea «Principal» con 100.00 y pide archivarla. Debe responder 409. Déjala a cero con un gasto, archívala y comprueba que solo aparece al incluir las archivadas.

## Categorías de ingresos y gastos

### CU-07 — Crear una categoría

`POST /categories`

**Entrada** Titular autenticado. Envía name y type, que puede ser INCOME o EXPENSE.

**201** Crea la categoría activa. Permite usar el mismo nombre en tipos diferentes. El tipo queda fijo.

**Prueba** 409 por nombre repetido dentro del mismo tipo y titular. Crear «Comida» y luego « comida » deja una sola categoría.

### CU-08 — Elegir una categoría

`GET /categories`

**Entrada** Titular autenticado. Filtra por type y, si lo desea, usa `includeArchived=true`.

**200** Lista las categorías activas por nombre e id. Al preparar un gasto, el cliente puede pedir solo EXPENSE.

**Prueba** 400 por tipo desconocido. Sin coincidencias devuelve una lista vacía. El filtro predeterminado oculta las archivadas.

### CU-09 — Modificar el catálogo

`PATCH /categories/{id}`

**Entrada** Categoría propia. Envía name o archived. Puede cambiar ambos a la vez.

**200** Renombra, archiva o reactiva la categoría sin alterar las cifras anteriores. Los informes muestran el nombre actual.

**Prueba** 409 si hay una regla activa al archivar o si el nombre está ocupado. 400 si intenta cambiar el tipo.

#### Ejemplo de comprobación

Crea «Sueldo» como INCOME y «Comida» como EXPENSE. `GET /api/v1/categories?type=EXPENSE` debe ofrecer «Comida» y excluir «Sueldo».

## Registro y consulta de movimientos

### CU-10 — Anotar un ingreso o un gasto

`POST /transactions`

**Entrada** Cuenta y categoría activas. Envía accountId, categoryId, type, amount y date. note es opcional.

**201** Comprueba que los tipos coincidan y registra el importe una vez. Un gasto de 25.50 reduce un saldo de 100.00 a 74.50.

**Prueba** 422 por importe no positivo, fecha futura o tipo incompatible. 409 por referencia archivada. El saldo se conserva si falla.

### CU-11 — Buscar movimientos

`GET /transactions`

**Entrada** Titular autenticado. Filtros opcionales por from, to, accountId, categoryId, type, page y size.

**200** Combina los filtros y devuelve la página de ingresos y gastos vigentes, del más reciente al más antiguo.

**Prueba** 400 si from supera to. 404 por filtro de cuenta ajena. Una página fuera del total devuelve items vacío y conserva total.

### CU-12 — Revisar un apunte

`GET /transactions/{id}`

**Entrada** Titular con el id de un movimiento vigente de su historial.

**200** Devuelve cuenta, categoría, fecha, tipo, importe, nota y origen. Permite distinguir entre alta manual, regla e importación.

**Prueba** 404 si es ajeno, se anuló o no existe. Consultarlo dos veces deja los saldos intactos.

#### Ejemplo de comprobación

Prueba `GET /api/v1/transactions?from=2026-05-01&to=2026-05-31&type=EXPENSE&page=0&size=20` con un gasto el 31 de mayo y otro el 1 de junio. Solo debe aparecer el primero.

## Correcciones y cierre mensual

### CU-13 — Corregir un movimiento

`PATCH /transactions/{id}`

**Entrada** Apunte vigente con referencias activas. Admite amount, date, categoryId y note. Para vaciar la nota usa una cadena vacía.

**200** Valida el resultado completo y sustituye los campos en una transacción. Cambiar un gasto de 25.50 a 20.00 libera 5.50.

**Prueba** 422 por categoría incompatible. 409 si la cuenta o categoría está archivada. 400 al intentar cambiar cuenta o tipo.

### CU-14 — Anular un apunte equivocado

`DELETE /transactions/{id}`

**Entrada** Movimiento propio vigente en una cuenta activa. No requiere cuerpo.

**204** Marca el apunte como anulado, lo excluye del historial normal y revierte su efecto en saldos, presupuestos e informes.

**Prueba** 404 en la segunda anulación. 409 por cuenta archivada. Anular un gasto de 20.00 devuelve exactamente 20.00 una vez.

### CU-15 — Cerrar el mes

`GET /reports/summary`

**Entrada** Titular autenticado. Envía month y, opcionalmente, accountId.

**200** Suma ingresos y gastos del mes y devuelve net como diferencia. Excluye aperturas, transferencias y anulaciones.

**Prueba** 400 por mes inválido. Sin actividad devuelve tres ceros. Con ingresos de 500.00 y gastos de 30.00, net vale 470.00.

#### Ejemplo de comprobación

Si registraste el tipo equivocado, anula el apunte y crea uno nuevo. Cambiar la fecha de mayo a junio, en cambio, requiere solo CU-13. Revisa el resumen de ambos meses.

## Transferencias internas

### CU-16 — Mover fondos entre cuentas

`POST /transfers`

**Entrada** Dos cuentas propias activas. Envía fromAccountId, toAccountId, amount y date, con la cabecera Idempotency-Key.

**201** Registra un único traspaso con dos efectos opuestos. Repetir la clave y el mismo cuerpo devuelve el 201 original.

**Prueba** 422 si las cuentas coinciden o la fecha es futura. 409 por cuenta archivada o clave reutilizada con otros datos.

### CU-17 — Consultar traspasos

`GET /transfers`

**Entrada** Titular autenticado. Admite accountId, from, to, page y size.

**200** Busca traspasos vigentes. El filtro de cuenta coincide tanto con el origen como con el destino. Cada id aparece una vez.

**Prueba** 404 por cuenta ajena. 400 por intervalo invertido. Un traspaso aparece en ambas consultas de cuenta y una sola vez en el total.

### CU-18 — Anular un traspaso

`DELETE /transfers/{id}`

**Entrada** Titular de un traspaso vigente con ambas cuentas activas.

**204** Anula la operación completa en una transacción. Restituye el importe al origen y lo descuenta del destino.

**Prueba** 409 si una cuenta está archivada. 404 si ya se anuló. La suma de saldos antes y después debe coincidir.

#### Ejemplo de comprobación

Con 580.00 en Principal y 0.00 en Reserva, traspasa 50.00. Los saldos serán 530.00 y 50.00. Anula la operación y comprueba que se restauran ambos valores iniciales.

## Presupuestos mensuales

### CU-19 — Fijar un límite de gasto

`PUT /budgets/{month}/{categoryId}`

**Entrada** Categoría propia de gasto activa. Indica mes y categoría en la ruta y limit en el cuerpo.

**200** Crea o sustituye el único límite de esa categoría y mes. Calcula el gasto ya registrado y el disponible en todas las cuentas.

**Prueba** 422 por categoría de ingreso o límite no positivo. 409 si está archivada. Dos envíos iguales dejan un solo límite.

### CU-20 — Comprobar el disponible

`GET /budgets`

**Entrada** Titular autenticado. Envía month para consultar sus límites, incluso los de categorías archivadas.

**200** Por categoría devuelve limit, spent, remaining y exceeded. Se permiten gastos por encima del límite.

**Prueba** 400 por mes inválido. Un límite de 80.00 con gastos de 95.00 deja −15.00 y activa exceeded. La igualdad no lo activa.

### CU-21 — Retirar un límite

`DELETE /budgets/{month}/{categoryId}`

**Entrada** Presupuesto propio existente. Indica month y categoryId en la ruta.

**204** Elimina solo el límite de ese mes. Mantiene todos los movimientos y los límites de otros meses.

**Prueba** 404 si el límite no existe. Tras retirarlo, el gasto del resumen mensual sigue siendo el mismo.

#### Ejemplo de comprobación

Usa PUT con month igual a 2026-05 y el id de Comida. Envía `{"limit":"80.00"}`. Si ya hay gastos de 20.00, la consulta debe devolver remaining igual a 60.00.

## Análisis y exportación

### CU-22 — Identificar los mayores gastos

`GET /reports/categories`

**Entrada** Titular autenticado. Indica month y, si quiere limitar el análisis, accountId.

**200** Agrupa gastos vigentes por categoría, incluidos los archivados en el historial. Ordena por total descendente e id.

**Prueba** 400 por mes inválido. Sin gastos devuelve una lista vacía. La suma de los grupos debe igualar expenses del resumen.

### CU-23 — Comparar varios meses

`GET /reports/trends`

**Entrada** Titular autenticado. Envía fromMonth y toMonth, con accountId opcional.

**200** Calcula la misma métrica que el resumen para cada mes en orden ascendente. Rellena con ceros los meses sin actividad.

**Prueba** 400 por orden inverso o por más de 12 meses inclusivos. De enero a marzo devuelve tres filas aunque febrero esté vacío.

### CU-24 — Descargar el historial

`GET /exports/transactions`

**Entrada** Titular autenticado. Indica from y to. Admite los mismos filtros de cuenta, categoría y tipo que la búsqueda.

**200** Entrega un CSV UTF-8 de movimientos vigentes con cabecera, sin paginar. Protege el texto que pueda interpretarse como fórmula.

**Prueba** 400 por rango invertido. 422 si supera 366 días inclusivos. Sin resultados entrega solo la cabecera.

#### Ejemplo de comprobación

El CSV usa coma y la cabecera date,type,amount,categoryId,note. Escapa comillas y encierra entre comillas los campos que lo necesiten. Usa importes con punto decimal.

## Movimientos recurrentes

### CU-25 — Programar un apunte mensual

`POST /recurrences`

**Entrada** Cuenta y categoría activas. Envía accountId, categoryId, type, amount y startDate. Admite note.

**201** Crea una regla mensual activa desde mañana o después. Usa el día de inicio y lo ajusta al último día de cada mes corto.

**Prueba** 422 si el inicio ya llegó o el tipo es incompatible. 409 por referencia archivada. Crear la regla no cambia el saldo actual.

### CU-26 — Consultar próximas ejecuciones

`GET /recurrences`

**Entrada** Titular autenticado. Puede filtrar por active para ver reglas activas o pausadas.

**200** Devuelve la plantilla, su estado y nextDate para las activas. Ordena por próxima fecha y deja las pausadas al final.

**Prueba** 400 por filtro inválido. Una regla del 31 de enero de 2027 debe programar el 28 de febrero y luego el 31 de marzo.

### CU-27 — Pausar, reanudar o ajustar

`PATCH /recurrences/{id}`

**Entrada** Regla propia. Envía active, amount o note. Los cambios solo afectan al futuro.

**200** Al reanudar busca la siguiente fecha posterior a hoy. Omite los meses en pausa y conserva los apuntes ya generados.

**Prueba** 409 al activar con referencias archivadas. 422 por importe inválido. Reenviar `active=true` a una regla activa preserva la fecha.

#### Ejemplo de comprobación

Si el proceso se detiene varios días, al volver procesa cada vencimiento pendiente de las reglas activas una sola vez. La pareja formada por regla y fecha debe ser única.

## Importación controlada de CSV

### CU-28 — Previsualizar un archivo

`POST /imports`

**Entrada** Cuenta propia activa. Envía accountId y file en multipart/form-data. Se admiten hasta 1.000 filas de datos y 2 MiB.

**201** Valida formato, fechas y categorías. Conserva durante 24 horas un lote con errores por fila y estado READY o INVALID. No contabiliza nada.

**Prueba** 413 por exceso de tamaño o filas. 422 por cabecera incorrecta. Una fila errónea deja el lote INVALID y el saldo intacto.

### CU-29 — Revisar el resultado de la carga

`GET /imports/{id}`

**Entrada** Titular del lote. Indica el id recibido al subir el CSV.

**200** Devuelve estado, número de filas, cantidad aplicada e incidencias con número de línea y motivo. El titular puede corregir el archivo y subir otro.

**Prueba** 404 por lote ajeno. 410 si venció sin confirmar. Consultar varias veces un lote READY no crea movimientos.

### CU-30 — Aplicar un lote válido

`POST /imports/{id}/confirm`

**Entrada** Lote propio READY y vigente. No envía cuerpo. El id del lote identifica el intento.

**200** Revalida todas las filas y las aplica en una transacción. Marca el lote CONFIRMED. Repetir el mismo id devuelve el resultado anterior.

**Prueba** 409 por lote inválido, referencias archivadas o archivo ya aplicado en otro lote. 410 por caducidad. Un fallo deja cero altas.

#### Ejemplo de comprobación

El CSV debe usar la cabecera de CU-24. La primera fila de datos es la línea 2. Rechaza lotes idénticos ya aplicados a la misma cuenta. Dos filas idénticas dentro del archivo generan una incidencia.

## Metas de ahorro

### CU-31 — Definir una meta

`POST /goals`

**Entrada** Titular autenticado. Envía name, target y, de forma opcional, dueDate.

**201** Crea una meta activa con saved en cero. El progreso procede de aportes declarados y no afecta al saldo de las cuentas.

**Prueba** 422 por objetivo no positivo o vencimiento anterior a hoy. 409 si ya existe el nombre. La creación no genera gastos.

### CU-32 — Revisar el progreso

`GET /goals`

**Entrada** Titular autenticado. Puede usar `includeArchived=true`. Por defecto obtiene solo metas activas.

**200** Devuelve objetivo, acumulado, importe pendiente y reached. Ordena por nombre e id. Si se supera el objetivo, el pendiente queda en cero.

**Prueba** 400 por filtro inválido. Con 120.00 aportados y objetivo de 100.00, saved sigue en 120.00 y reached es verdadero.

### CU-33 — Revisar el objetivo o archivarlo

`PATCH /goals/{id}`

**Entrada** Meta propia. Envía uno o más campos entre name, target, dueDate y archived.

**200** Actualiza el objetivo y recalcula el progreso sin modificar aportes. Se puede reactivar una meta archivada.

**Prueba** 422 si la nueva fecha ya pasó o el objetivo es cero. 409 por nombre duplicado. Reducir el objetivo puede marcar la meta como cumplida.

#### Ejemplo de comprobación

Una meta de 300.00 con 75.00 aportados deja 225.00 pendientes. Si vence mañana y no alcanza el objetivo, sigue activa hasta que el titular decida archivarla.

## Aportes a metas de ahorro

### CU-34 — Registrar un aporte

`POST /goals/{id}/contributions`

**Entrada** Meta propia activa. Envía amount y date, con la cabecera Idempotency-Key.

**201** Añade un aporte y recalcula el acumulado. Repetir clave y datos recupera el mismo 201. El registro es informativo.

**Prueba** 409 si la meta está archivada o la clave cambia de contenido. 422 por fecha futura. Dos reintentos de 50.00 suman solo 50.00.

### CU-35 — Consultar aportes

`GET /goals/{id}/contributions`

**Entrada** Meta propia, incluso archivada. Admite page y size.

**200** Lista los aportes vigentes por fecha e id descendentes. Permite comprobar cómo se formó el acumulado de la meta.

**Prueba** 404 por meta ajena. 400 por tamaño inválido. La suma de todas las páginas sin cambios concurrentes equivale a saved.

### CU-36 — Anular un aporte

`DELETE /goals/{id}/contributions/{contributionId}`

**Entrada** Meta propia activa y aporte vigente que pertenezca a esa meta.

**204** Anula el aporte y recalcula saved, remaining y reached. No crea movimientos bancarios.

**Prueba** 404 si el aporte se anuló o corresponde a otra meta. 409 por meta archivada. Anular 20.00 de 110.00 deja 90.00.

#### Ejemplo de comprobación

Si se anota un aporte en la meta equivocada, anúlalo y repite el alta en la meta correcta. El histórico de ingresos y gastos debe ser idéntico antes y después.

## Pruebas integradas de aceptación

Ejecuta los pasos en orden con el reloj de prueba fijado en el 20 de mayo de 2026. Ana y Luis son titulares distintos. Conserva los identificadores que devuelve la API.

| Casos | Acción de Ana | Resultado esperado |
| --- | --- | --- |
| 01–09 | Registra a Ana en EUR. Abre Principal con 100,00 y Reserva con 0,00. Crea Sueldo y Comida. | Principal tiene 100,00. El resumen de mayo aún devuelve cero en los tres campos. |
| 10–12 | Anota un ingreso de 500,00 y un gasto de 25,50 en Principal el 12 de mayo. | Saldo de 574,50. La lista filtrada por EXPENSE contiene solo el gasto. |
| 13–15 | Cambia el gasto a 20,00. Registra y anula otro gasto de 7,00. | Saldo de 580,00 y neto de 480,00. Repetir la anulación devuelve 404. |
| 16–18 | Traspasa 50,00 a Reserva. Repite con la misma clave y cuerpo. | Principal queda en 530,00 y Reserva en 50,00. El neto sigue en 480,00. |
| 19–24 | Fija 80,00 para Comida en mayo. Consulta el desglose y exporta ese mes. | Quedan 60,00. Comida suma 20,00. El CSV contiene dos filas de datos. |
| 25–27 | Programa un gasto de 5,00 para el 31 de mayo. Ejecuta dos veces el proceso ese día. | Solo se crea un gasto. La siguiente ejecución corresponde al 30 de junio. |
| 28–30 | Carga un gasto de 10,00 de Comida del 20 de mayo. Confirma dos veces el mismo lote. | Tras confirmar hay 35,00 de gastos en mayo y quedan 45,00 del presupuesto. |
| 31–36 | Crea una meta de 100,00. Aporta 50,00 dos veces con la misma clave y luego anula el aporte. | El acumulado pasa de 0 a 50,00 y vuelve a 0. Los saldos suman 565,00. |

## Aislamiento y conservación de los datos

**Aislamiento.** Luis intenta leer, filtrar, editar y anular un recurso de Ana. Cada intento debe devolver 404. Comprueba aparte que sin sesión recibe 401.

**Atomicidad.** Fuerza un fallo a mitad de una importación. Ninguna fila debe persistir. Al reintentar el mismo lote válido, cada fila debe aparecer una sola vez.
