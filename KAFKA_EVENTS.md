# Kafka employee events

Employee lifecycle events are published asynchronously using a transactional outbox and consumed into `employee_events`.

## Events and topics

- Successful employee creation emits `EmployeeCreatedEvent` to `employee.created.v1`.
- Active-to-inactive transition through the existing `DELETE /employees/{id}` operation emits `EmployeeStatusChangedEvent` to `employee.status-changed.v1`.
- Kafka message key is `employeeId`, preserving ordering for events for the same employee.
- Payloads include event ID, event type/version, UTC occurrence time and employee ID; status-change events also include old/new status. Employee PII is not included.
- Topic names are configurable with `KAFKA_EMPLOYEE_CREATED_TOPIC` and `KAFKA_EMPLOYEE_STATUS_CHANGED_TOPIC`. Bootstrap server is `KAFKA_BOOTSTRAP_SERVERS` (default `localhost:9092`); consumer group is `KAFKA_CONSUMER_GROUP` (default `employee-management`).

Topics are auto-created with one partition and one replica for local development. Production topic replication and partitioning must be provisioned and reviewed for the target cluster.

## Consistency, history and delivery

Employee mutation and outbox event are persisted within the same local JPA transaction. A scheduled publisher sends pending messages and marks them published only after Kafka acknowledges. A crash after Kafka accepts a message but before it is marked can produce redelivery; delivery is at least once. Consumers deduplicate using unique `event_id` and persist history before the listener returns and the record offset is acknowledged.

The `employee_events` history records event type/version, employee, optional old/new status, occurrence time and consumption time. The event payload excludes personal data.

Listeners retry failures three times with a one-second fixed backoff, then publish to `<topic>.DLT`. Monitor DLTs and replay records deliberately after addressing the underlying issue. Offset reset defaults to `latest` so a new group does not replay all retained records by default; configure `KAFKA_AUTO_OFFSET_RESET` after reviewing replay/retention needs. Event ID deduplication makes deliberate replays safe for the history table.

## Local run

Start Kafka at `localhost:9092` and run `mvn spring-boot:run`. Override the address with `KAFKA_BOOTSTRAP_SERVERS`. No Kafka credentials are stored in the repository.

## API behavior note

The existing `DELETE /employees/{id}` operation now performs soft deactivation (ACTIVE -> INACTIVE), rather than a physical delete. Repeating the request for an already inactive employee does not publish another event. Missing employees remain a no-op, preserving the existing behavior.

## Operational limitations

The outbox and history tables currently rely on the project's Hibernate schema generation setting. There is no versioned database migration tool in the project yet. Production deployment should use a reviewed schema migration, appropriate broker security, monitoring/alerts for outbox age and DLT volume, and production-grade topic replication.
