# Banking Microservices

Aplicación de prueba técnica bancaria implementada como dos microservicios independientes. Customer Service gestiona personas y clientes; Account Service gestiona cuentas, movimientos y reportes. La comunicación de cambios de clientes se realiza de forma asíncrona por RabbitMQ.

## Arquitectura

```mermaid
flowchart LR
    P[Postman / cliente REST] --> CS[customer-service :8081]
    P --> AS[account-service :8082]
    CS --> CDB[(PostgreSQL customer_db)]
    AS --> ADB[(PostgreSQL account_db)]
    CS --> OB[Outbox transaccional]
    OB -->|customer.events / cliente.*| R[(RabbitMQ)]
    R -->|account.customer.events| AS
    AS --> CP[Proyección local de cliente]
    AS --> ADB
```

Cada servicio es dueño de su base de datos. Account Service identifica al cliente por `clienteId`, sin FK ni consulta directa a customer-service. Una proyección local alimentada por eventos permite validar clientes y generar reportes.

### Tecnologías

- Java 21, Spring Boot 3.5.x, Maven.
- Spring Web, Spring Data JPA, Hibernate y Flyway.
- PostgreSQL 16; una instancia/base/volumen lógico independiente para cada servicio.
- RabbitMQ 3.13 Management y Spring AMQP.
- JUnit 5, Mockito, Spring Boot Test y H2 para pruebas.
- Docker, Docker Compose y Postman.

## Estructura

```text
.
├── src/main/java/com/bank/customer/
│   ├── api/                 # Controlador, DTOs, mapper, errores HTTP
│   ├── application/         # Casos de uso, excepciones y Outbox/publicador
│   ├── config/              # Configuración compartida del servicio
│   └── domain/              # Persona, Cliente y repositorios
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/        # Migraciones Flyway de customer-service
├── src/test/java/           # Pruebas unitarias, API e integración JPA
├── account-service/
│   ├── src/main/java/com/bank/account/
│   │   ├── api/             # Controladores, DTOs, mappers y errores
│   │   ├── application/    # Casos de uso de cuentas, movimientos y reportes
│   │   ├── domain/          # Entidades, enums y repositorios
│   │   └── infrastructure/ # RabbitMQ y proyección/idempotencia
│   ├── src/main/resources/db/migration/
│   └── src/test/java/
├── postman/                 # Colección y environment importables
├── Dockerfile               # customer-service
├── account-service/Dockerfile
├── docker-compose.yml
├── BaseDatos.sql
└── .env.example
```

## Decisiones técnicas

- La jerarquía JPA usa `JOINED`: `personas.persona_id` es la PK y `clientes.persona_id` es simultáneamente PK/FK. El campo funcional `clienteId` es único y distinto de la PK de persistencia; las cuentas usan ese identificador para no acoplarse a customer-service.
- El saldo monetario utiliza `BigDecimal`. Depósitos se registran positivos y retiros negativos. El saldo inicial debe ser no negativo; no se permite que una operación deje saldo negativo. Si el saldo no alcanza, se responde el texto exacto `Saldo no disponible`.
- Los movimientos y la actualización del saldo se ejecutan en una transacción. Se usa bloqueo pesimista de la cuenta para serializar las operaciones concurrentes. Una falla revierte el movimiento y el saldo.
- El reporte recibe cliente y rango de fechas inclusivo. Se muestran movimientos en el rango y saldo al cierre de `fechaHasta`; las fechas se interpretan en UTC.
- Los eventos se guardan en un Outbox dentro de la transacción de cliente y se publican al broker con reintentos. Así, una caída temporal de RabbitMQ no pierde el cambio confirmado en la base del cliente. Account Service guarda IDs procesados y versiones para tolerar duplicados y eventos antiguos. Fallos reiterados se enrutan a DLQ.
- En una baja se publica `cliente.desactivado` antes de completar la eliminación local; el evento conserva el estado inactivo en la proyección del consumidor. Los reportes históricos/cuentas existentes quedan en Account Service.
- Las credenciales por defecto de Compose son únicamente para desarrollo local. Sobrescribir en entornos reales.

## Requisitos previos

- Docker Desktop en ejecución con Docker Compose v2.
- Postman para ejecutar la colección (opcional).
- Para ejecutar Maven directamente: Java 21 y Maven 3.9 o superior. No hace falta instalar Maven para usar Docker Compose; la imagen de construcción compila los servicios.

## Variables de entorno

Compose lee un archivo `.env` en la raíz de manera automática. Puede copiar el ejemplo:

```powershell
Copy-Item .env.example .env
```

| Variable | Valor local por defecto | Uso |
|---|---:|---|
| `CUSTOMER_SERVICE_PORT` | 8081 | Puerto HTTP de customer-service en el host |
| `ACCOUNT_SERVICE_PORT` | 8082 | Puerto HTTP de account-service en el host |
| `CUSTOMER_DB_PORT` | 5433 | Puerto PostgreSQL de customer |
| `ACCOUNT_DB_PORT` | 5434 | Puerto PostgreSQL de account |
| `RABBITMQ_PORT` | 5672 | Puerto AMQP |
| `RABBITMQ_MANAGEMENT_PORT` | 15672 | Panel RabbitMQ |
| `CUSTOMER_DB_USER` / `CUSTOMER_DB_PASSWORD` | customer / customer | Acceso local a customer_db |
| `ACCOUNT_DB_USER` / `ACCOUNT_DB_PASSWORD` | account / account | Acceso local a account_db |
| `RABBITMQ_USER` / `RABBITMQ_PASSWORD` | app / app | Acceso local al broker |

Si se cambian credenciales y ya existen volúmenes de base de datos, las variables de inicialización de PostgreSQL no alteran los usuarios existentes. En un entorno desechable se pueden recrear los volúmenes con `docker compose down -v`; esto elimina los datos guardados.

## Ejecución con Docker Compose

Desde la raíz:

```powershell
docker compose up --build
```

Para iniciar en segundo plano: `docker compose up --build -d`. Compose espera las comprobaciones de salud de PostgreSQL y RabbitMQ antes de iniciar los servicios. Servicios disponibles:

- customer-service: http://localhost:8081
- account-service: http://localhost:8082
- RabbitMQ Management: http://localhost:15672 (app / app por defecto)
- PostgreSQL customer: localhost:5433
- PostgreSQL account: localhost:5434

Detener sin borrar datos: `docker compose down`. Las bases usan volúmenes nombrados persistentes.

## API REST

Las respuestas de error usan JSON con timestamp, status, error, message, path y detalles de validación. Errores de validación normalmente responden 400; recursos no encontrados 404; duplicados o restricciones de negocio 409.

| Servicio | Método | Ruta | Función |
|---|---|---|---|
| Customer | POST | `/clientes` | Crear persona y cliente |
| Customer | GET | `/clientes` | Listar |
| Customer | GET | `/clientes/{personaId}` | Consultar |
| Customer | PUT | `/clientes/{personaId}` | Reemplazar datos |
| Customer | PATCH | `/clientes/{personaId}` | Actualizar campos enviados |
| Customer | DELETE | `/clientes/{personaId}` | Eliminar |
| Account | POST | `/cuentas` | Crear cuenta |
| Account | GET | `/cuentas` | Listar cuentas |
| Account | GET | `/cuentas/{cuentaId}` | Consultar cuenta |
| Account | PUT | `/cuentas/{cuentaId}` | Actualizar cuenta |
| Account | POST | `/movimientos` | Registrar depósito/retiro |
| Account | GET | `/movimientos` | Listar movimientos |
| Account | GET | `/movimientos/{movimientoId}` | Consultar movimiento |
| Account | PUT | `/movimientos/{movimientoId}` | Actualizar movimiento |
| Account | PATCH | `/movimientos/{movimientoId}` | Actualizar parcialmente |
| Account | GET | `/reportes?clienteId=...&fechaDesde=YYYY-MM-DD&fechaHasta=YYYY-MM-DD` | Estado de cuenta |

Los identificadores de persona, cuenta y movimiento son UUID generados por el servicio. En customer, la contraseña se acepta en la entrada, se cifra con BCrypt y nunca forma parte de la respuesta. Los valores de cuenta aceptados son `AHORROS` y `CORRIENTE`; tipos de movimiento: `DEPOSITO` y `RETIRO`.

### Ejemplos

Crear cliente:

```http
POST http://localhost:8081/clientes
Content-Type: application/json

{
  "clienteId": "CLI-001",
  "contrasena": "ClaveSegura123",
  "estado": true,
  "nombre": "Ana Pérez",
  "genero": "Femenino",
  "edad": 30,
  "identificacion": "ID-001",
  "direccion": "Calle 1",
  "telefono": "3000000000"
}
```

Crear cuenta: primero espere unos segundos tras crear el cliente para que el evento RabbitMQ actualice la proyección local.

```http
POST http://localhost:8082/cuentas
Content-Type: application/json

{
  "numeroCuenta": "AC-001",
  "tipoCuenta": "AHORROS",
  "saldoInicial": 100.00,
  "estado": true,
  "clienteId": "CLI-001"
}
```

Depósito de 25:

```http
POST http://localhost:8082/movimientos
Content-Type: application/json

{
  "cuentaId": "UUID_DE_LA_CUENTA",
  "fecha": "2026-12-12T12:00:00Z",
  "tipoMovimiento": "DEPOSITO",
  "valor": 25.00
}
```

Retiro de 10 usa `"tipoMovimiento": "RETIRO"` y `"valor": -10.00`. Reporte ejemplo: `GET http://localhost:8082/reportes?clienteId=CLI-001&fechaDesde=2026-12-01&fechaHasta=2026-12-31`.

### Postman

Importe ambos archivos desde **Import**:

- `postman/Banking-Microservices.postman_collection.json`
- `postman/Banking-Microservices.postman_environment.json`

Seleccione el environment **Banking Microservices Local**. La colección guarda los UUID recibidos en variables. Use identificadores únicos si vuelve a correr el flujo, pues identificaciones y números de cuenta tienen restricciones únicas. Ejecute primero crear cliente, espere a que el consumidor asíncrono lo replique y después cree la cuenta. El request de eliminación se encuentra señalado para ejecutarse al final. Incluye operaciones CRUD/CRU, reportes, errores 404, duplicado, rango inválido y retiro sin saldo.

## Base de datos SQL

`BaseDatos.sql` contiene los esquemas de ambos servicios, con restricciones e índices. Es un script maestro de `psql` que ejecuta la sección indicada con una variable y se conecta a la base correspondiente. Para una base externa vacía, con `psql` instalado y accesible desde la raíz:

```powershell
psql -h localhost -p 5433 -U customer -d customer_db -v customer_schema=1 -f BaseDatos.sql
psql -h localhost -p 5434 -U account -d account_db -v account_schema=1 -f BaseDatos.sql
```

Se solicitarán las contraseñas. Si se personalizaron usuarios, puertos o bases, ajuste los argumentos. En Compose se usan migraciones Flyway; no ejecute el script sobre las mismas bases ya migradas.

## Pruebas

Con Java 21 y Maven disponibles:

```powershell
mvn clean verify
mvn -f account-service/pom.xml clean verify
```

También puede usar `mvn test` en cada proyecto. La suite cubre dominio Cliente, API/persistencia, BCrypt y Outbox, idempotencia de eventos, movimientos y saldo, concurrencia/rollback y reportes. Los tests de integración con H2 no necesitan Docker; para comprobar RabbitMQ real se puede levantar Compose y seguir el flujo de Postman descrito arriba.

## Comunicación RabbitMQ

Customer Service publica JSON versionado en el topic exchange durable `customer.events`, con routing keys `cliente.creado`, `cliente.actualizado` y `cliente.desactivado`. Account Service consume la cola durable `account.customer.events`; los mensajes fallidos persistentes van a `account.customer.events.dlq` luego de reintentos. El evento contiene datos mínimos de referencia del cliente y nunca incluye la contraseña.

