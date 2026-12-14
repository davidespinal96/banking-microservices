# Auditoría final de la prueba técnica

Fecha de auditoría: 12 de diciembre de 2026. Fuente revisada: `docs/ENUNCIADO.md`, copiada de la transcripción adjunta de la conversación porque originalmente no estaba en el checkout.

## Matriz de cumplimiento

| Requisito | Implementación / evidencia | Estado | Observaciones |
|---|---|---|---|
| 1. Dos microservicios independientes | `pom.xml`, `account-service/pom.xml`, aplicaciones Spring Boot separadas y servicios/bases distintos en `docker-compose.yml` | Completo | Cada servicio compila por separado y usa su base. |
| 2. Herencia Persona/Cliente | `Persona.java`, `Cliente.java`, `ClientePersistenceTest.java` | Completo | JPA `JOINED`; `clientes.persona_id` comparte PK y es FK a `personas`. `clienteId` es identificador de negocio único, distinto de la PK heredada. La prueba JPA persistió y consultó la herencia. |
| 3. CRUD Cliente | `ClienteController.java`, `ClienteService.java`, DTOs, `ClienteApiIntegrationTest.java` | Completo | POST/GET/PUT/PATCH/DELETE; se comprobó con MockMvc y endpoints desplegados. PATCH permite campos opcionales y rechaza cadenas en blanco. |
| 4. CRU Cuenta | `CuentaController.java`, `CuentaService.java`, DTOs | Completo | POST/GET colección/GET id/PUT; unicidad de número y validación de proyección del cliente. |
| 5. CRU Movimiento | `MovimientoController.java`, `MovimientoService.java`, DTOs | Completo | POST/GET colección/GET id/PUT/PATCH; movimiento unido a cuenta local. |
| 6. Comunicación asíncrona | Outbox en customer-service; `RabbitTopology.java`, `ClienteEventConsumer.java`, `ClienteProjectionService.java` en account-service | Completo | Eventos creado/actualizado/desactivado, reintentos, DLQ e idempotencia. Se probó el alta de cliente, la proyección por RabbitMQ y la creación posterior de una cuenta. |
| 7. Actualización consistente de saldos | `MovimientoService.java`, `CuentaRepository.java`, `MovimientoTransactionTest.java` | Completo | BigDecimal, signo de depósito/retiro, transacción, bloqueo pesimista, recálculo cronológico y rollback. Pruebas de concurrencia y rollback pasan. |
| 8. Saldo insuficiente | `CuentaService.java`, manejador global de account-service, pruebas transaccionales | Completo | Endpoint devolvió HTTP 409 con el mensaje exacto `Saldo no disponible`; operación rechazada no agregó el movimiento. |
| 9. Estado de cuenta | `ReporteController.java`, `ReporteService.java`, DTOs de reporte y pruebas | Completo | Reporte por cliente y rango inclusivo, con múltiples cuentas, detalle de movimientos y saldo a la fecha final. Contrato elegido: `clienteId`, `fechaDesde`, `fechaHasta` en `/reportes`; el enunciado no fija nombres inequívocos para esos parámetros. El reporte se validó en Docker con saldo de cierre 130.0. |
| 10. Prueba unitaria de Cliente | `ClienteDomainTest.java` | Completo | Comprueba estado inicial, propiedades heredadas y operaciones de dominio. |
| 11. Prueba de integración | `ClienteApiIntegrationTest.java`, pruebas Spring Boot/H2 de Account Service | Completo | La prueba API utiliza MockMvc, contexto Spring y JPA/H2; no es únicamente un mock de retorno. |
| 12. Docker | Dockerfiles, `docker-compose.yml`, `.dockerignore` | Parcial | Se levantaron los cinco contenedores y se ejercitó el flujo integrado. La última ejecución de `docker compose up --build` no pudo descargar el POM de Maven desde Maven Central porque BuildKit informó `Network is unreachable`. Para validar el código auditado, se empaquetaron los JAR ya compilados en imágenes de runtime locales y se arrancó Compose. Los Dockerfiles multi-stage requieren acceso a Maven Central en una primera construcción sin caché. |
| 13. `BaseDatos.sql` | `BaseDatos.sql` | Completo | Ejecutado con `psql` incluido en PostgreSQL sobre dos bases temporales aisladas; creó 3 tablas customer y 4 account. Las bases temporales se eliminaron después. |
| 14. Postman | `postman/Banking-Microservices.postman_collection.json`, environment correspondiente | Completo | Newman ejecutó la colección v2.1 completa contra el stack: 22 requests, 23 aserciones, 0 fallos. La limpieza quedó al final y el rango inválido se corrigió. |
| 15. README | `README.md` | Completo | Incluye arquitectura, decisiones, entorno, endpoints, ejemplos, SQL, Postman, Docker y pruebas. |
| 16. Consistencia y calidad | Código, migraciones y suites de pruebas | Parcial | Transacciones y validaciones principales comprobadas. La separación de responsabilidades es funcional, pero las interfaces Repository extienden `JpaRepository` en el paquete `domain`, por lo que no es Clean Architecture estricta. Las credenciales por defecto son débiles y solo apropiadas para desarrollo local; para producción hacen falta secretos gestionados, TLS, políticas de red y observabilidad. |

### Requisitos de entrega adicionales del enunciado

| Entregable | Evidencia | Estado | Observaciones |
|---|---|---|---|
| Archivo SQL | `BaseDatos.sql` | Completo | Script ejecutado en dos bases temporales limpias aisladas; se verificó el número de tablas y luego se eliminaron esas bases. |
| Postman JSON | `postman/` | Completo | Colección ejecutada correctamente mediante Newman, el runner CLI compatible con Postman. |
| Archivo comprimido | `Banking-Microservices.zip` | Completo | Contiene fuentes y documentación, incluido archivos ocultos de configuración de desarrollo; excluye `target` y `.env`. |
| Repositorio público GitHub y URL | Repositorio `davidespinal96/banking-microservices`, remoto `origin`, rama `main` | Completo | Proyecto publicado en https://github.com/davidespinal96/banking-microservices con commits agrupados por funcionalidad. |

## Problemas encontrados y corregidos

1. No existía `docs/ENUNCIADO.md` en el checkout. Se incorporó la transcripción adjunta como documento de referencia para que la auditoría tenga fuente trazable.
2. El DTO de PATCH de Cliente tenía `@NotBlank` en todos los campos opcionales, por lo que una actualización de un solo campo devolvía HTTP 400. Se cambió a restricciones opcionales que permiten omisión, pero rechazan valores en blanco. Se añadió una prueba de integración para este caso.
3. Los procesos de Java se ejecutaban como root. Ambos Dockerfiles ahora ejecutan la aplicación como `appuser` (UID 10001).
4. La colección Postman colocaba el DELETE antes de crear cuentas, y su caso de fechas inválidas enviaba fechas iguales. Moví la limpieza al último grupo y dejé un rango inequívocamente invertido. Newman pasó los 22 requests (23 aserciones).
5. No había reglas de exclusión de contexto/secretos ni `.gitignore`. Se añadieron `.dockerignore` por servicio y `.gitignore` para excluir artefactos y el archivo local `.env`.
6. No se encontró un defecto de saldo; se corroboró con dos retiros concurrentes, rollback y una secuencia API de depósito, retiro, PUT/PATCH y reporte.

## Verificaciones ejecutadas

- `mvn clean verify`: customer-service, BUILD SUCCESS, 10 pruebas, 0 fallos.
- `mvn -f account-service/pom.xml clean verify`: BUILD SUCCESS, 15 pruebas, 0 fallos.
- `docker compose config --quiet`: configuración válida.
- Contenedores: customer-service, account-service, PostgreSQL customer, PostgreSQL account y RabbitMQ levantados; ambas bases y RabbitMQ reportaron healthy.
- Smoke test HTTP/RabbitMQ:
  - Cliente: POST 201, GET 200, PUT 200, PATCH 200, DELETE 204.
  - Cuenta: POST 201, GET 200, PUT 200.
  - Movimiento: POST depósito/retiro 201, GET 200, PUT 200, PATCH 200.
  - Reporte: 200, saldo al corte 130.0.
  - Retiro sin saldo: 409, `Saldo no disponible`.
- `docker inspect`: ambos procesos de servicio usan `appuser`.
- JSON de Postman y configuración Compose: parse/configuración válida. Newman: 22 requests y 23 aserciones, 0 fallos. SQL: ejecución real en bases temporales aisladas.
- ZIP: verificado, 93 archivos, excluye `target` y `.env`.

## Problemas pendientes / límites de la comprobación

- La ejecución final de `docker compose up --build` requiere acceso a Maven Central desde BuildKit. En esta sesión el builder no tuvo conectividad. El stack de la versión auditada sí se levantó a partir de los JAR compilados y se probó funcionalmente.
- `psql` no está instalado en Windows; se usó el cliente incluido en las imágenes PostgreSQL para ejecutar el script contra bases temporales aisladas.
- La colección completa se ejecutó con Newman; no se hizo importación interactiva en la aplicación Postman.
- El proyecto se publicó en GitHub en `https://github.com/davidespinal96/banking-microservices`, rama `main`.

## Instrucciones de ejecución y prueba

Requisitos: Docker Desktop en ejecución y red disponible durante la primera descarga de imágenes y dependencias Maven.

Desde la raíz del proyecto:

```powershell
Copy-Item .env.example .env   # opcional; los valores predeterminados son de desarrollo
docker compose up --build
```

URLs:

- Customer Service: `http://localhost:8081/clientes`
- Account Service: `http://localhost:8082/cuentas`, `/movimientos`, `/reportes`
- RabbitMQ Management: `http://localhost:15672`

Para ejecutar todas las pruebas:

```powershell
mvn clean verify
mvn -f account-service/pom.xml clean verify
```

Para Postman, importar los dos JSON en `postman/`, seleccionar el environment Banking Microservices Local, ejecutar Crear cliente, esperar la propagación asíncrona y luego crear cuenta. Los identificadores de prueba se regeneran en el pre-request de alta.

Para detener los servicios sin borrar los datos: `docker compose down`. No usar `docker compose down -v` si se requiere conservar las bases.

## Defensa técnica en entrevista

- Explicar por qué `JOINED` refleja la especialización Cliente y por qué `persona_id` compartida es la PK/FK, mientras `clienteId` sirve como clave de negocio entre servicios.
- Describir Outbox: evento y cliente se confirman en una misma transacción local; el publicador reintenta; RabbitMQ entrega al consumidor; IDs/versiones hacen el consumo idempotente. Aclarar que Outbox ofrece entrega al menos una vez, no una transacción distribuida.
- Defender el bloqueo `PESSIMISTIC_WRITE` en la cuenta para serializar movimientos y mostrar el test con dos retiros concurrentes. Explicar que el recálculo ordena por fecha/ID y permite edición histórica con rollback si genera saldo negativo.
- Explicar separación de datos: account-service tiene una proyección local mínima, nunca accede a la base de customer-service ni mantiene FK entre servicios.
- Explicar el reporte: parámetros de fechas ISO, rango inclusivo interpretado en UTC, detalle dentro del rango y saldo acumulado a fecha final.
- Reconocer límites pendientes con claridad: credenciales de desarrollo, falta de TLS/gestión de secretos/observabilidad, adapters persistentes no separados del dominio y dependencia de red en una compilación Docker limpia.



