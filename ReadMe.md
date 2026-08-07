# Event Sourcing

Event Sourcing is an architectural pattern where the state of an application is determined by a sequence of events rather than just storing the current state. Instead of updating a record in place, every change is captured as an immutable event and appended to an event store.

## Context and Problem

The traditional approach to persistence:
- Maps classes to database tables
- Fields of those classes to table columns
- Instances of those classes to rows in those tables

The Trouble with Traditional Persistence

- Object-Relational impedance mismatch
- Lack of aggregate history
- Implementing audit logging
- Lack of event publishing

## Event Sourcing Pattern
### Definition

- When an application creates or updates an aggregate, it inserts the events emitted by the aggregate into the EVENTS table
- An application loads an aggregate from the event store by retrieving its events and replaying them to build its latest state
- Loading an aggregate consists of the following three steps:
  1. Load the events for the aggregate
  2. Create an aggregate instance by using its default constructor
  3. Iterate through the events, calling `apply()`

### Benefits of Event Sourcing

- Reliably publishes domain events
- Preserves the history of aggregates
- Mostly avoids the O/R impedance mismatch problem
- Provides developers with a time machine

### Event Sourcing Challenges

- Handling concurrent updates
- Performance
- Idempotent message processing
- Evolving domain events

### Axon Framework

[Axon Framework](https://www.axoniq.io/products/axon-framework) is a Java library for building event-sourced, CQRS applications. It provides:

- **Aggregates** (`@Aggregate`): Domain objects that encapsulate business logic and emit events via `@CommandHandler`/`@EventSourcingHandler`
- **Command Gateway & Command Bus**: Encapsulate user intentions and route them to the aggregate that handles them
- **Events**: Immutable records of state changes
- **Read Models**: Optimized projections for querying, updated by `@EventHandler` methods
- **Event Store**: Pluggable storage (JPA/relational, Axon Server, etc.) — this project uses a JPA event store on PostgreSQL

## References

- [Axon Framework Documentation](https://docs.axoniq.io/reference-guide/)
- [Event Sourcing Pattern - Microsoft](https://docs.microsoft.com/en-us/azure/architecture/patterns/event-sourcing)
- [CQRS Pattern - Martin Fowler](https://martinfowler.com/bliki/CQRS.html)

## How It Works in This Project

```
┌─────────────┐     ┌──────────────┐     ┌─────────────────┐
│   Command   │────▶│  Aggregate   │────▶│  Domain Event   │
│ (Intent)    │     │ (Business    │     │ (State Change)  │
└─────────────┘     │  Logic)      │     └────────┬────────┘
                    └──────────────┘              │
                                                  ▼
                    ┌──────────────┐     ┌─────────────────┐
                    │  Read Model  │◀────│  Event Store    │
                    │ (Query View) │     │ (PostgreSQL)    │
                    └──────────────┘     └────────┬────────┘
                                                  │
                                                  ▼
                                         ┌─────────────────┐
                                         │     Kafka       │
                                         │ (Integration)   │
                                         └─────────────────┘
```

### Example Flow: Creating a Customer

1. **Command**: `CreateCustomerCommand` is sent with customer details
2. **Aggregate**: `CustomerAggregate` validates and emits `CustomerCreatedEvent`
3. **Event Store**: Event is persisted to PostgreSQL
4. **Read Model**: `CustomerReadModel` is updated for fast queries
5. **Integration**: Event is published to Kafka for other services

## Axon Framework Concepts

Axon is built around a small set of annotated building blocks wired together by Spring Boot's
autoconfiguration. This is what each one does and where to find it in this codebase.

| Concept | Annotation / Type | Purpose | Where |
|---|---|---|---|
| **Aggregate** | `@Aggregate` | A domain object identified by an ID, whose state is rebuilt by replaying its own events rather than being read from a row. Encapsulates the business rules for one customer. | [`CustomerAggregate`](src/customer-domain/src/main/java/com/openmind/customer/domain/aggregate/CustomerAggregate.java) |
| **Aggregate identifier** | `@AggregateIdentifier` | Marks the field Axon uses to route commands to the right aggregate instance and to key its event stream. | `CustomerAggregate.id` |
| **Command** | plain message class | An immutable request expressing intent ("create this customer"). Carries `@TargetAggregateIdentifier` so Axon knows which aggregate it's for. | [`CreateCustomerCommand`](src/customer-domain/src/main/java/com/openmind/customer/domain/command/CreateCustomerCommand.java), `DeleteCustomerCommand`, `ChangeCustomerEmailAddressCommand` |
| **Command handler** | `@CommandHandler` | A constructor or method on the aggregate that validates a command and, if valid, applies an event. Never mutates state directly — only `apply()`s events. | The `handle(...)` methods and constructor on `CustomerAggregate` |
| **Command gateway** | `CommandGateway` | The entry point application code uses to send a command and (optionally) wait for the result. | Injected into [`CustomerCommandService`](src/customer-domain/src/main/java/com/openmind/customer/domain/service/CustomerCommandService.java), which also translates Axon's exception-based failures (`AggregateNotFoundException`, domain exceptions) back into the sealed `*Result` types the API returns |
| **Domain event** | plain message class | An immutable record of something that happened. Once applied, it's the source of truth — aggregate state is a projection of its events. | [`CustomerCreatedEvent`](src/customer-domain/src/main/java/com/openmind/customer/domain/event/CustomerCreatedEvent.java), `CustomerDeletedEvent`, `CustomerEmailChangedEvent` |
| **Event sourcing handler** | `@EventSourcingHandler` | Mutates the aggregate's in-memory fields in response to one of its own events — this is what runs both when an event is first applied *and* when the aggregate is reloaded by replaying its history. | The `on(...)` methods on `CustomerAggregate` |
| **Event store** | `EventStorageEngine` (JPA-backed) | Where every event ever applied is durably persisted, keyed by aggregate ID and sequence number. Autoconfigured onto the same PostgreSQL database as the read model (tables `domain_event_entry` / `snapshot_event_entry`), no manual wiring required. | `axon-spring-boot-starter` + `spring-boot-starter-data-jpa` in [`customer-api`](src/customer-api/pom.xml) |
| **Event handler / projection** | `@EventHandler` | Reacts to events *outside* the aggregate to keep a read model up to date or trigger side effects (like publishing an integration event). Unlike `@EventSourcingHandler`, it doesn't rebuild aggregate state. | [`CustomerProjection`](src/customer-application/src/main/java/com/openmind/customer/application/projection/CustomerProjection.java) — writes `CustomerReadModel` rows and publishes to Kafka |
| **Processing group** | `@ProcessingGroup` | Names the event processor a set of `@EventHandler` methods run on, so its threading/consistency mode can be configured independently of other handlers. | `CustomerProjection` is `@ProcessingGroup("customer-projection")`, configured as `mode: subscribing` in [`application.yml`](src/customer-api/src/main/resources/application.yml) so the read model updates synchronously in the same call as the command — matching the original EventFlow subscriber's behavior, rather than Axon's default async `TrackingEventProcessor` |
| **Query** | plain message class | A read request, separate from commands, expressing "what do you want to know" rather than "what do you want to happen". | [`GetCustomerByIdQuery`](src/customer-application/src/main/java/com/openmind/customer/application/query/GetCustomerByIdQuery.java) |
| **Query handler** | `@QueryHandler` | Answers a query, typically by reading the projection built by an event handler. | [`CustomerQueryHandler`](src/customer-application/src/main/java/com/openmind/customer/application/query/CustomerQueryHandler.java) |
| **Query gateway** | `QueryGateway` | The entry point application code uses to send a query and get a result back. | Injected directly into [`CustomerController`](src/customer-api/src/main/java/com/openmind/customer/api/controller/CustomerController.java) |
| **Read model** | JPA `@Entity` | The queryable, denormalized projection built purely from events — this is what `GET /customer/{id}` actually reads, never the aggregate/event store. | [`CustomerReadModel`](src/customer-infrastructure/src/main/java/com/openmind/customer/infrastructure/readmodel/CustomerReadModel.java) |

A few choices worth calling out because they diverge from Axon's defaults:

- **Serialization is Jackson, not XStream.** Axon defaults to XStream, which whitelists only the
  main application class's package for deserialization; since the domain events live in a sibling
  package, that rejects them outright. `axon.serializer.general: jackson` in `application.yml`
  switches to Jackson (already on the classpath for the web layer), which also makes the stored
  event JSON human-readable.
- **The projection is subscribing, not tracking.** Axon's default `TrackingEventProcessor` polls
  the event store asynchronously on its own thread — a `GET` immediately after a `POST` could see a
  stale (or missing) read model. Declaring `CustomerProjection`'s processing group as `subscribing`
  makes it run synchronously as part of the same command dispatch, which is what the original
  EventFlow subscriber did.

## Setup

### Prerequisites

- JDK 21
- Maven 3.9+
- Docker & Docker Compose

### Run Infrastructure

```bash
docker compose --profile infra up -d
```

This starts:
- **Redpanda** (Kafka) on port 9092
- **PostgreSQL** on port 5433
- **Redpanda Console** on port 8080

### Build

```bash
mvn install
```

Builds all five modules (`customer-contract`, `customer-domain`, `customer-application`,
`customer-infrastructure`, `customer-api`) and generates the Avro-based Kafka message
classes from the schemas in `src/customer-contract/src/main/avro`.

### Database Migrations

No manual step needed — Flyway runs the read-model migration (`customer_read_models` table)
automatically on startup, and Axon's own JPA event-store tables are created by Hibernate.

### Run the API

```bash
java -jar src/customer-api/target/customer-api.jar --spring.profiles.active=dev
```

The `dev` profile points at the infra started above and runs the API on port **8090**
(Redpanda Console already occupies 8080 on the host, so the default `application.yml`
port of 8080 is only used for the containerized/production profile).

### API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/customer` | Create a new customer |
| GET | `/customer/{id}` | Get customer by ID |
| POST | `/customer/{id}/email` | Update customer email |
| DELETE | `/customer/{id}` | Delete a customer |
