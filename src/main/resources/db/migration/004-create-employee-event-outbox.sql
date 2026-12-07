--liquibase formatted sql

--changeset dioneitrindade:004-create-employee-event-outbox
CREATE TABLE employee_event_outbox (
    event_id VARCHAR(36) PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    event_version INTEGER NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    employee_id BIGINT NOT NULL,
    payload CLOB NOT NULL,
    published_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_employee_event_outbox_pending
    ON employee_event_outbox(published_at, occurred_at);

--rollback DROP TABLE employee_event_outbox;
