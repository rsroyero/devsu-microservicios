# Devsu - Prueba técnica de microservicios

Dos microservicios Spring Boot que se comunican de forma asíncrona por Kafka:

| Microservicio | Puerto | Agrupa | Endpoints | Base de datos |
| --- | --- | --- | --- | --- |
| `customer-service` | 8081 | Persona, Cliente | `/api/clientes` | `customers_db` |
| `account-service` | 8082 | Cuenta, Movimientos, Reportes | `/api/cuentas`, `/api/movimientos`, `/api/reportes` | `accounts_db` |

```
                 POST/PUT/DELETE /api/clientes
                            │
                  ┌─────────▼─────────┐      topic customer-events       ┌───────────────────┐
                  │  customer-service │ ───────────────────────────────▶ │  account-service  │
                  │      (8081)       │   CUSTOMER_CREATED / UPDATED /   │      (8082)       │
                  └─────────┬─────────┘   DELETED  (key = customerId)    └─────────┬─────────┘
                            │                                                      │
                     customers_db                                            accounts_db
                   (person, customer)                     (account, account_transaction, customer)
```

## Funcionalidades

| | Dónde |
| --- | --- |
| F1 CRUD de Cliente, CRU de Cuenta y Movimiento | `/api/clientes`, `/api/cuentas`, `/api/movimientos` |
| F2 Movimientos positivos y negativos que actualizan el saldo | `Account.register` |
| F3 "Saldo no disponible" | `InsufficientBalanceException` → 422 |
| F4 Estado de cuenta por rango de fechas y cliente | `/api/reportes` |
| F5 Prueba unitaria de la entidad Cliente | `customer-service`: `CustomerTest` |
| F6 Prueba de integración | `account-service`: `PersistenceAdaptersTest` (JPA contra Postgres real) |
| F7 Despliegue en contenedores | `docker-compose.yml` y un `Dockerfile` por servicio |

## Tecnologías

- Java 21, Spring Boot 4.2, Maven
- PostgreSQL 18: una base de datos por microservicio
- Apache Kafka 4.3 en modo KRaft (sin ZooKeeper)
- Docker y Docker Compose
- JUnit 5 y Mockito para los tests; Postman para validar los endpoints

## Despliegue con Docker

Requisito: Docker Desktop (o Docker Engine con Compose v2). No hace falta tener Java ni Maven instalados: las
imágenes se compilan dentro de Docker.

```bash
docker compose up -d --build
```

Levanta 4 contenedores: `postgres`, `kafka`, `customer-service` y `account-service`. Los servicios esperan a que
Postgres y Kafka estén listos y tardan unos segundos más en arrancar. Están disponibles cuando responden:

```bash
curl http://localhost:8081/api/clientes
curl http://localhost:8082/api/cuentas
```

Para detener todo:

```bash
docker compose down        # conserva los datos
docker compose down -v     # borra también el volumen de Postgres (bases vacías en el próximo arranque)
```

### Base de datos

El esquema está en [`BaseDatos.sql`](BaseDatos.sql). Postgres lo ejecuta automáticamente la **primera vez** que
arranca con un volumen vacío: crea `customers_db` y `accounts_db` con sus tablas. Los servicios arrancan con
`ddl-auto=validate`: Hibernate solo comprueba que las entidades coincidan con el esquema, nunca lo modifica.

Si ya existía el volumen de una ejecución anterior, el script no se vuelve a ejecutar. Para recrear las bases:
`docker compose down -v` y luego `docker compose up -d --build`.

### Configuración

Los valores por defecto funcionan sin cambios. Variables disponibles en ambos servicios:

| Variable | Valor por defecto | Uso |
| --- | --- | --- |
| `DB_HOST`, `DB_PORT`, `DB_NAME` | `localhost`, `5432`, `customers_db` / `accounts_db` | Conexión a Postgres |
| `DB_USERNAME`, `DB_PASSWORD` | `devsu`, `devsu` | Credenciales de Postgres (también las usa `docker-compose.yml`) |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:29092` | Kafka (en Docker: `kafka:9092`) |
| `CUSTOMER_EVENTS_TOPIC` | `customer-events` | Topic de los eventos de cliente |
| `SERVER_PORT` | `8081` / `8082` | Puerto HTTP |

Los servicios corren con `TZ=America/Guayaquil`, así las fechas de los movimientos coinciden con las fechas locales
del reporte.

## Ejecución local (sin Docker)

Requisito: Java 21. No hace falta instalar Maven: cada servicio incluye Maven Wrapper (`mvnw`).

Los servicios necesitan Postgres y Kafka. Lo más simple es levantar solo esos dos contenedores, que ya exponen los
puertos que usan los valores por defecto (`localhost:5432` y `localhost:29092`):

```bash
docker compose up -d postgres kafka
```

Con un Postgres y un Kafka propios: crear las bases con `psql -U devsu -d postgres -f BaseDatos.sql` y ajustar las
variables de [Configuración](#configuración) (`DB_*`, `KAFKA_BOOTSTRAP_SERVERS`).

Luego, cada servicio en su propia terminal:

```bash
cd customer-service && ./mvnw spring-boot:run
cd account-service && ./mvnw spring-boot:run
```

En Windows: `mvnw.cmd spring-boot:run`. Los puertos 8081 y 8082 deben estar libres: si los contenedores de los
servicios están corriendo, detenerlos antes con `docker compose stop customer-service account-service`.

## Endpoints

Base: `http://{servidor}:{puerto}/api/...`

### customer-service (8081)

| Método | Ruta | Descripción |
| --- | --- | --- |
| `POST` | `/api/clientes` | Crea un cliente (201) |
| `GET` | `/api/clientes` | Lista los clientes |
| `PUT` | `/api/clientes/{customerId}` | Actualiza un cliente; la contraseña es opcional |
| `DELETE` | `/api/clientes/{customerId}` | Elimina un cliente (204) |

```json
{
  "name": "Jose Lema",
  "gender": "MALE",
  "age": 30,
  "identification": "1000000001",
  "address": "Otavalo sn y principal",
  "phone": "098254785",
  "password": "1234",
  "active": true
}
```

Respuesta:

```json
{
  "customerId": "3f2a6c1e-8d4b-4c1a-9a57-2b8e0f6d9c41",
  "name": "Jose Lema",
  "gender": "MALE",
  "age": 30,
  "identification": "1000000001",
  "address": "Otavalo sn y principal",
  "phone": "098254785",
  "active": true
}
```

`customerId` es un UUID que genera el servicio; es el identificador del cliente en la API y en los eventos, y el
valor que se usa para crear sus cuentas y pedir su reporte. La contraseña se guarda cifrada con BCrypt y nunca se
devuelve.

### account-service (8082)

| Método | Ruta | Descripción |
| --- | --- | --- |
| `POST` | `/api/cuentas` | Crea una cuenta (201) |
| `GET` | `/api/cuentas` | Lista las cuentas |
| `PUT` | `/api/cuentas/{numeroCuenta}` | Cambia el tipo y el estado de una cuenta |
| `POST` | `/api/movimientos` | Registra un movimiento (201) |
| `GET` | `/api/movimientos` | Lista los movimientos |
| `PUT` | `/api/movimientos/{id}` | Cambia el valor del último movimiento de una cuenta |
| `GET` | `/api/reportes?fecha={desde},{hasta}&cliente={customerId}` | Estado de cuenta (F4) |

```json
{ "accountNumber": "478758", "type": "SAVINGS", "initialBalance": 2000, "active": true, "customerId": "<uuid>" }
```

```json
{ "accountNumber": "478758", "amount": -575 }
```

- `type` de la cuenta: `SAVINGS` (Ahorros) o `CHECKING` (Corriente).
- `amount` positivo es un depósito y negativo un retiro; el tipo de movimiento se deduce del signo y 0 se rechaza.
#### Reporte "Estado de cuenta" (F4)

```
GET /api/reportes?fecha=2022-02-01,2022-02-10&cliente=<uuid>
```

Fechas en formato `yyyy-MM-dd`, ambos días incluidos. Respuesta:

```json
[
  {
    "Fecha": "8/2/2022",
    "Cliente": "Marianela Montalvo",
    "Numero Cuenta": "496825",
    "Tipo": "Ahorros",
    "Saldo Inicial": 540.00,
    "Estado": true,
    "Movimiento": -540.00,
    "Saldo Disponible": 0.00
  },
  {
    "Fecha": "10/2/2022",
    "Cliente": "Marianela Montalvo",
    "Numero Cuenta": "225487",
    "Tipo": "Corriente",
    "Saldo Inicial": 100.00,
    "Estado": true,
    "Movimiento": 600.00,
    "Saldo Disponible": 700.00
  }
]
```

La respuesta es una lista plana con una fila por movimiento, ordenada por fecha, con los mismos campos y nombres
del ejemplo del enunciado. Cada fila trae la cuenta del movimiento, su saldo inicial y el saldo disponible que dejó
el movimiento, así que una misma respuesta contiene las cuentas del cliente con sus saldos y el detalle de sus
movimientos. El nombre del cliente sale de la copia local de `account-service`, sin llamar a `customer-service`.

### Errores

Los errores siguen el formato *Problem Details* (RFC 9457):

```json
{ "status": 422, "title": "Business rule violated", "detail": "Saldo no disponible" }
```

| Código | Cuándo |
| --- | --- |
| 400 | Datos inválidos, movimiento de valor 0, formato de fecha inválido |
| 404 | Cliente, cuenta o movimiento inexistente |
| 409 | Número de cuenta duplicado, o dos movimientos simultáneos sobre la misma cuenta |
| 422 | Regla de negocio: saldo insuficiente (`Saldo no disponible`, F3) o editar un movimiento que no es el último |

## Pruebas

### Colección Postman

[`Devsu-Microservicios.postman_collection.json`](Devsu-Microservicios.postman_collection.json) recorre los casos
de uso del enunciado (1 a 5) y los casos de error. Para ejecutarla:

1. Desplegar sobre bases vacías: `docker compose down -v` y `docker compose up -d --build`.
2. En Postman: *Import* → seleccionar el archivo.
3. Abrir la colección → *Run* (Collection Runner) y ejecutar todo en orden.

Cada request valida su respuesta. Los requests guardan en variables de la colección los datos que usan los
siguientes (`joseId`, `marianelaId`, `juanId`, `movimientoJuanId`), y el primer request de cuentas espera 3
segundos para que el cliente llegue a `account-service` por Kafka. El servidor y los puertos están en las variables
`servidor`, `puertoClientes` y `puertoCuentas`.

Para repetirla hay que volver a empezar con bases vacías: los números de cuenta ya existirían.

### Tests unitarios y de integración

Los tests de arranque de contexto y los de persistencia usan el Postgres de Docker, así que primero:

```bash
docker compose up -d postgres kafka
```

Luego, en cada microservicio:

```bash
cd customer-service && ./mvnw test     # 18 tests
cd account-service && ./mvnw test      # 32 tests
```

En Windows: `mvnw.cmd test`.

## Decisiones de diseño

- **Arquitectura limpia (puertos y adaptadores):** cada servicio tiene tres capas: `domain` (modelo y reglas de
  negocio), `application` (casos de uso y puertos) e `infrastructure` (web, persistencia, mensajería y
  configuración). La capa `application` no depende de Spring: los casos de uso se registran como beans en
  `UseCaseConfig`.
- **Comunicación asíncrona:** `customer-service` guarda el cambio en su base y luego publica un evento en Kafka.
  `account-service` lo consume y mantiene una copia local del cliente (`customerId`, nombre), que usa para validar
  que el cliente existe al crear una cuenta y para el nombre del reporte. Así ningún servicio llama al otro por
  HTTP ni accede a su base.
- **Orden de los eventos:** la clave del mensaje es el `customerId`, así todos los eventos de un cliente van a la
  misma partición y se procesan en orden. Aplicar un evento dos veces da el mismo resultado.
- **Si Kafka no está disponible**, el cambio del cliente queda guardado, el error se registra en el log y el evento
  se pierde. Es una simplificación consciente: la alternativa robusta es el patrón *transactional outbox*.
- **Saldo disponible:** se guarda en la cuenta (`balance`) y se actualiza con cada movimiento en la misma
  transacción. La cuenta usa bloqueo optimista (`@Version`): si dos movimientos llegan a la vez, uno se rechaza
  con 409 y el saldo nunca queda inconsistente.
- **Dinero** con `BigDecimal` y `NUMERIC(15,2)`.
- **Editar un movimiento** solo se permite sobre el último de la cuenta: cambiar uno anterior obligaría a
  recalcular todos los saldos posteriores.
- **Cuentas y movimientos no tienen `DELETE`:** el enunciado pide CRUD para Cliente y CRU para Cuenta y Movimiento.

## Rendimiento, escalabilidad y resiliencia

Qué contempla la solución y qué haría falta para llevarla a producción.

### Escalabilidad

- Los servicios no guardan estado entre peticiones: se pueden levantar varias instancias de cada uno detrás de un
  balanceador.
- Cada servicio tiene su propia base de datos, así que se escala y se despliega por separado.
- El topic `customer-events` tiene 3 particiones y `account-service` consume en un grupo (`account-service`): hasta
  3 instancias se reparten los eventos sin perder el orden por cliente, porque la clave `customerId` manda todos
  los eventos de un cliente a la misma partición.
- **Para producción:** Kafka y Postgres corren con un solo nodo. Haría falta un clúster de Kafka con factor de
  replicación 3 y Postgres con réplicas de lectura (el reporte podría leer de una réplica).

### Rendimiento

- El saldo disponible se guarda en la cuenta: registrar un movimiento actualiza una fila en lugar de sumar todo el
  historial.
- El reporte se arma con la copia local del cliente, sin llamadas HTTP a `customer-service`.
- **Para producción:** paginación en los listados `GET` (hoy devuelven todos los registros) e índices en
  `account_transaction (account_id, transaction_date)` y `account (customer_id)` para que el reporte no se degrade
  cuando crezca el volumen de movimientos.

### Resiliencia

- Los servicios no se llaman entre sí: si `account-service` cae, `customer-service` sigue funcionando. Kafka
  conserva los eventos y, al volver, `account-service` los procesa desde donde se quedó.
- El productor usa `acks=all` e idempotencia: un reintento no duplica el evento en el topic.
- El consumidor es idempotente: procesar un evento dos veces deja la copia del cliente igual.
- El bloqueo optimista de la cuenta evita que dos movimientos simultáneos dejen un saldo incorrecto.
- En Docker Compose, los servicios esperan a que Postgres y Kafka pasen su *healthcheck* antes de arrancar.
- **Para producción:** *transactional outbox* para no perder eventos si Kafka falla (ver
  [Decisiones de diseño](#decisiones-de-diseño)), un *dead letter topic* para los eventos que fallan
  repetidamente, y *health checks* de los servicios para que un orquestador (por ejemplo, Kubernetes) los reinicie.

## Estructura

```
.
├── BaseDatos.sql                              esquema de las dos bases
├── Devsu-Microservicios.postman_collection.json
├── docker-compose.yml
├── customer-service/
│   ├── Dockerfile
│   └── src/main/java/com/devsu/customers/
│       ├── domain/          model, exception, event
│       ├── application/     port, service, dto
│       └── infrastructure/  web, persistence, messaging, security, config
└── account-service/
    ├── Dockerfile
    └── src/main/java/com/devsu/accounts/
        ├── domain/          model, exception
        ├── application/     port, service, dto
        └── infrastructure/  web, persistence, messaging, config
```
