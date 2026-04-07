# Mapping This Example to Your Job Description

## Java + Spring Boot Microservices

- Spring Boot producer endpoint (`OrderCommandController`)
- Decoupled async processing via Kafka
- Separate producer and consumer runtime modes

## Kafka Expertise (Producer/Consumer/Event-Driven)

- Producer publishes `order.created`
- Consumer subscribes and handles event processing
- Event contract represented by `OrderCreatedEvent`

## AWS Experience + S3

- Uses AWS SDK v2 for S3 integration
- Local S3-compatible endpoint (MinIO) for development
- Direct mapping path to AWS S3 in production

## Aurora PostgreSQL

- Uses PostgreSQL schema + JPA model (`orders` table)
- Aurora PostgreSQL is wire-compatible with PostgreSQL
- Local pattern maps directly to Aurora cluster usage

## MongoDB for Transitory/NoSQL Storage

- Alternate consumer mode stores order documents directly in MongoDB
- Lets you demonstrate document-model persistence off the same Kafka event

## Microservices Architecture

- API tier separated from processing tier by Kafka topic
- Allows independent scaling of producer and consumer concerns
- Natural extension to multiple services and bounded contexts

## UI (Angular Preferred)

UI is intentionally omitted to keep this sample focused on backend event flow.
Natural extension:
- Angular page posts order requests to `/api/orders`
- Operations dashboard visualizes processing state from Postgres/Mongo

## Suggested Next Iterations

1. Split producer and consumer into two deployable services.
2. Add DLQ topic and retry/backoff policy.
3. Add idempotency guard (upsert or conflict handling).
4. Add OpenAPI spec and contract tests.
5. Add Terraform or CDK for AWS deployment resources.
