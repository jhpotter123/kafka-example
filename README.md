# Kafka + Spring Boot + Aurora(PostgreSQL) + Mongo + S3 Example

I use this as a starting infrastructure to get this technology stack up and running quickly and to demonstrate my understanding of this to job recruiters.

This is a compact, interview-ready sample showing event-driven microservice flow:

1. REST API receives an order request.
2. Producer publishes `order.created` to Kafka.
3. Consumer processes the event.
4. Data lands in one primary store at a time:
- Aurora-compatible PostgreSQL or
- MongoDB
5. Event JSON is archived to S3-compatible object storage.

## Why this helps

You can use this as a quick mental model for discussing:
- Producer/consumer responsibilities
- Event contracts and idempotent persistence patterns
- Relational vs document persistence tradeoffs
- AWS migration path (local -> managed services)

## Tech Stack

- Java 17
- Spring Boot 3.3
- Spring Kafka
- Spring Data JPA + PostgreSQL
- Spring Data MongoDB
- AWS SDK v2 (S3)
- Flyway migrations
- Docker Compose for Kafka, MongoDB, and MinIO

## Run Locally

Use local PostgreSQL for the relational version of the example:

```bash
brew install postgresql@16
PG_PREFIX="$(brew --prefix postgresql@16)"
export PATH="$PG_PREFIX/bin:$PATH"
PGDATA="$(brew --prefix)/var/postgresql@16"
mkdir -p "$PGDATA"
[[ -f "$PGDATA/PG_VERSION" ]] || initdb -D "$PGDATA"
pg_ctl -D "$PGDATA" -l "$PGDATA/server.log" start

psql postgres -c "CREATE ROLE orders_user LOGIN PASSWORD 'orders_pass';" 2>/dev/null || true
createdb -O orders_user orders 2>/dev/null || true
```

The PostgreSQL consumer profile is already configured for this database:
- DB host `localhost`
- DB port `5432`
- DB name `orders`
- DB user `orders_user`
- DB password `orders_pass`

### 1) Start infrastructure

```bash
docker compose up -d
```

This starts Kafka, MongoDB, and MinIO. PostgreSQL is expected to be your local install.

Docker must be running before this step. On macOS, start Docker Desktop first, then verify the stack with:

```bash
docker compose ps
docker compose logs kafka --tail=50
```

You should see the `kafka` service listed and healthy before starting the consumer app.

### 2) Start the producer app

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=producer -Dspring-boot.run.jvmArguments="-DSERVER_PORT=8080"
```

### 3) Start one consumer app

PostgreSQL consumer:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=consumer,postgres -Dspring-boot.run.jvmArguments="-DSERVER_PORT=8081"
```

MongoDB consumer:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=consumer,mongo -Dspring-boot.run.jvmArguments="-DSERVER_PORT=8081"
```

Run one consumer profile at a time. That is the storage engine toggle.

### 4) Publish an order

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "cust-123",
    "amount": 42.50,
    "currency": "USD"
  }'
```

Response example:

```json
{
  "status": "accepted",
  "orderId": "b8d2ac4e-cf90-4284-8dd1-f6a26f58d0f1"
}
```

### 5) Query persisted order

```bash
curl http://localhost:8081/api/orders/<orderId>
```

The producer is the app on `8080`.
The consumer is the app on `8081`.
The consumer both listens to Kafka and exposes a read endpoint so you can confirm what was stored.

## Sequence Diagram

```mermaid
sequenceDiagram
  participant C as Client
  participant P as Producer App (8080)
  participant K as Kafka (order.created)
  participant S as Consumer App (8081)
  participant D as Active DB (Postgres or Mongo)
  participant O as MinIO/S3

  C->>P: POST /api/orders
  P->>K: publish OrderCreatedEvent
  K-->>S: deliver OrderCreatedEvent
  S->>D: persist order
  S->>O: write orders/{orderId}.json
  C->>S: GET /api/orders/{orderId}
  S-->>C: stored order payload
```

## Architecture (Local)

```text
Client -> Producer API (:8080) -> Kafka topic(order.created)
           |
           v
         Consumer App (:8081)
            |            |
            v            v
         Postgres or Mongo    MinIO(S3 API)
```

## AWS Production Mapping

- Kafka -> Amazon MSK
- PostgreSQL -> Amazon Aurora PostgreSQL
- MongoDB -> MongoDB Atlas or DocumentDB (if acceptable trade-offs)
- MinIO -> Amazon S3
- Deploy app -> ECS/Fargate, EKS, or App Runner

See [docs/QUICKSTART.md](docs/QUICKSTART.md) and [docs/JOB_MAPPING.md](docs/JOB_MAPPING.md).
