# Quickstart and What To Notice

## 1. Event Contract

`OrderCreatedEvent` is your contract. In real systems:
- Version this event explicitly.
- Keep fields backward compatible.
- Consider schema registry for enforcement.

## 2. Producer Path

`POST /api/orders` creates an ID and publishes an event.
- API is decoupled from downstream processing latency.
- Returns `202 Accepted` to indicate async processing.
- Run this with the `producer` profile.

## 3. Consumer Path

The consumer does two things for each event:
- Writes the order to one active primary store.
- Writes JSON archive to S3 object storage.

Choose one consumer storage profile at runtime:
- `consumer,postgres` for Aurora/PostgreSQL-style persistence
- `consumer,mongo` for MongoDB document persistence

This pattern is useful when teams need to compare:
- Strong relational modeling and SQL access
- Flexible document storage with fewer up-front schema constraints

## 4. Aurora Relevance

Aurora PostgreSQL speaks PostgreSQL protocol, so local Postgres is a good dev surrogate.
Main production differences:
- HA/replica topology
- Failover behavior
- Parameter tuning and connection scaling

## 5. Interview Talking Points

- At-least-once delivery: design consumers to be idempotent.
- Use unique keys (`orderId`) and upsert/constraint strategy.
- Separate event ingestion model from query model if needed (CQRS-style read models).
- Add DLQ and retry policy for poison messages.
- Add observability: consumer lag, processing latency, failed event counts.
- Run producer and consumer as separate processes to make the microservice boundary obvious.
