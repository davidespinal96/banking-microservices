# Transcripción completa – Prueba Técnica/Práctica Backend (BP)

## Arquitectura Microservicio

### 1. Indicaciones generales

- Aplique todas las buenas prácticas de programación (como Clean Code, Clean Architecture), patrones de diseño (ejemplo: Repository), etc. que considere necesario (se tomará en cuenta este punto para la calificación).
- El manejo de entidades se debe manejar JPA / Entity Framework Core.
- Se debe aplicar un manejo de excepciones.
- Se debe realizar como mínimo una prueba unitaria.
- La solución se debe desplegar y funcionar en Docker.
- El propósito de este ejercicio es que puedas demostrar tus habilidades, aplicando buenas prácticas de programación. Puedes incluir más detalles si lo crees necesario.
- Posterior a la entrega de este ejercicio, dependiendo de los resultados, se podrá agendar una entrevista técnica donde deberás defender la solución planteada.

### 2. Herramientas y tecnologías utilizadas

- Si aplicaste para una posición con Java, utilizar Java Spring Boot. Si aplicaste para una posición con .NET, utilizar NetCore 5 o superior / Asp 4.8 o inferior.
- IDE de su preferencia.
- Base de Datos Relacional.
- Postman v9.13.2 (validador de API) / Karate DSL.

### 3. Requerimiento de Microservicios y Funcionalidades

Separar en 2 microservicios, agrupando:

- Microservicio 1: Cliente y Persona.
- Microservicio 2: Cuenta y Movimientos.

Debe contemplarse una comunicación asincrónica entre los 2 microservicios.

Cumplir las funcionalidades: F1, F2, F3, F4, F5. Es deseable la funcionalidad F6.

### 4. Consideraciones adicionales (para obtener la máxima puntuación)

Si quieres sobresalir, además de cumplir con los requisitos mencionados anteriormente, se espera la implementación de las funcionalidades F6 y F7.

La solución debe contemplar (no necesariamente implementado) factores como:

- Rendimiento.
- Escalabilidad.
- Resiliencia.

### 5. Generación de API REST (Application Programming Interface)

Manejar los verbos GET, POST, PUT, PATCH y DELETE para las acciones que apliquen según tu criterio.

#### Persona

Implementar la clase Persona con los siguientes datos:

- Nombre.
- Género.
- Edad.
- Identificación.
- Dirección.
- Teléfono.
- Debe manejar su clave primaria (PK).

#### Cliente

- Cliente debe manejar una entidad que herede de la clase Persona.
- Un cliente tiene: clienteid, contraseña, estado.
- El cliente debe tener una clave única (PK).

#### Cuenta

- Cuenta debe manejar una entidad.
- Una cuenta tiene: número cuenta, tipo cuenta, saldo inicial, estado.
- Debe manejar su clave única.

#### Movimientos

- Movimientos debe manejar una entidad.
- Un movimiento tiene: fecha, tipo movimiento, valor, saldo.
- Debe manejar su clave única.

### 6. Funcionalidades del API

Los API deben tener las siguientes operaciones:

#### F1: Generación de CRUD

Crear, leer, actualizar y eliminar en las entidades:

- Cliente: CRUD.
- Cuenta: CRU (crear, leer y actualizar).
- Movimiento: CRU (crear, leer y actualizar).

Los nombres de los endpoints a generar son:

- `/cuentas`
- `/clientes`
- `/movimientos`

#### F2: Registro de movimientos

Al registrar un movimiento en la cuenta se debe tener en cuenta lo siguiente:

- Para un movimiento se pueden tener valores positivos o negativos.
- Al realizar un movimiento se debe actualizar el saldo disponible.
- Se debe llevar el registro de las transacciones realizadas.

#### F3: Registro de movimientos sin saldo

Al realizar un movimiento que no cuente con saldo, debe alertar mediante el siguiente mensaje:

> Saldo no disponible

Defina, según su expertise, la mejor manera de capturar y mostrar el error.

#### F4: Reportes

Generar un reporte de "Estado de cuenta" especificando un rango de fechas y cliente.

Este reporte debe contener:

- Cuentas asociadas con sus respectivos saldos.
- Detalle de movimientos de las cuentas.

El endpoint que se debe utilizar para esto debe ser el siguiente:

`/reportes?fecha=rango fechas & cliente`

- El servicio del reporte debe retornar la información en formato JSON.
- Defina, según su expertise, la mejor manera de solicitar y retornar esta información.

#### F5: Pruebas unitarias

Implementar 1 prueba unitaria para la entidad de dominio Cliente.

#### F6: Pruebas de integración

Implementar 1 prueba de integración.

#### F7: Despliegue de la solución en contenedores

### 7. Casos de uso

Las siguientes tablas son solo una guía. Puedes incluir más campos según creas necesario.

#### 7.1. Creación de usuarios

| Nombres | Dirección | Teléfono | Contraseña | Estado |
|---|---|---|---|---|
| Jose Lema | Otavalo sn y principal | 098254785 | 1234 | True |
| Marianela Montalvo | Amazonas y NN.UU | 097548965 | 5678 | True |
| Juan Osorio | 13 junio y Equinoccial | 098874587 | 1245 | True |

#### 7.2. Creación de cuentas de usuario

| Número cuenta | Tipo | Saldo inicial | Estado | Cliente |
|---|---|---:|---|---|
| 478758 | Ahorros | 2000 | True | Jose Lema |
| 225487 | Corriente | 100 | True | Marianela Montalvo |
| 495878 | Ahorros | 0 | True | Juan Osorio |
| 496825 | Ahorros | 540 | True | Marianela Montalvo |

#### 7.3. Crear una nueva cuenta corriente para Jose Lema

| Número cuenta | Tipo | Saldo inicial | Estado | Cliente |
|---|---|---:|---|---|
| 585545 | Corriente | 1000 | True | Jose Lema |

#### 7.4. Realizar los siguientes movimientos

| Número cuenta | Tipo | Saldo inicial | Estado | Movimiento |
|---|---|---:|---|---|
| 478758 | Ahorros | 2000 | True | Retiro de 575 |
| 225487 | Corriente | 100 | True | Depósito de 600 |
| 495878 | Ahorros | 0 | True | Depósito de 150 |
| 496825 | Ahorros | 540 | True | Retiro de 540 |

#### 7.5. Listado de movimientos por fechas y usuario

| Fecha | Cliente | Número cuenta | Tipo | Saldo inicial | Estado | Movimiento | Saldo disponible |
|---|---|---|---|---:|---|---:|---:|
| 10/2/2022 | Marianela Montalvo | 225487 | Corriente | 100 | True | 600 | 700 |
| 8/2/2022 | Marianela Montalvo | 496825 | Ahorros | 540 | True | -540 | 0 |

Ejemplo JSON:

```json
{
  "Fecha": "10/2/2022",
  "Cliente": "Marianela Montalvo",
  "Numero Cuenta": "225487",
  "Tipo": "Corriente",
  "Saldo Inicial": 100,
  "Estado": true,
  "Movimiento": 600,
  "Saldo Disponible": 700
}
```

### 8. Instrucciones de despliegue / Entregables

- Generar el script de base de datos, entidades y esquema de datos, con el nombre BaseDatos.sql.
- Incluir archivo JSON de aplicación Postman para validación de los endpoints:
  
  `http://{servidor}:{puerto}/api/{metodo}...{Parámetros}`
- En el caso de usar Karate (si aplicaste para una posición con Java): incluir el set de pruebas en el proyecto JAVA, garantizando que se ejecuten junto a todos los tests.
- Crear un repositorio público en GitHub con todos los archivos generados y colocar la URL al repositorio en los comentarios de este ejercicio.
- Adicionalmente, subir un .zip o .rar con todos los archivos generados.

### Observaciones

La solución se debe desplegar y funcionar en Docker. Asegúrate de su funcionamiento. Cualquier instrucción necesaria para el despliegue, agregarla al README.

