--liquibase formatted sql

--changeset dioneitrindade:006-insert-fictitious-data
INSERT INTO departments (id, name, cost_center_code)
VALUES (9001, 'Engineering Test', 'DEPT-TEST-001');

INSERT INTO positions (id, title, level)
VALUES (9011, 'Developer Test', 'JUNIOR');

INSERT INTO positions (id, title, level)
VALUES (9012, 'Analyst Test', 'PLENO');

INSERT INTO positions (id, title, level)
VALUES (9013, 'Architect Test', 'SENIOR');

INSERT INTO employees (id, name, email, department_id, position_id, created_at, status)
VALUES (9021, 'Employee Test Active', 'employee.active@example.test', 9001, 9011,
        TIMESTAMP WITH TIME ZONE '2026-01-01 00:00:00+00', 'ACTIVE');

INSERT INTO employees (id, name, email, department_id, position_id, created_at, status)
VALUES (9022, 'Employee Test Inactive', 'employee.inactive@example.test', 9001, 9013,
        TIMESTAMP WITH TIME ZONE '2026-01-02 00:00:00+00', 'INACTIVE');

INSERT INTO employee_event_outbox
    (event_id, event_type, event_version, occurred_at, employee_id, payload, published_at)
VALUES
    ('test-event-created-0001', 'EmployeeCreatedEvent', 1,
     TIMESTAMP WITH TIME ZONE '2026-01-01 00:00:00+00', 9021,
     '{"eventId":"test-event-created-0001","eventType":"EmployeeCreatedEvent","eventVersion":1,"occurredAt":"2026-01-01T00:00:00Z","employeeId":9021}',
     NULL);

INSERT INTO employee_events
    (id, event_id, event_type, event_version, employee_id, previous_status, new_status,
     occurred_at, consumed_at)
VALUES
    (9031, 'test-event-status-0001', 'EmployeeStatusChangedEvent', 1, 9022,
     'ACTIVE', 'INACTIVE',
     TIMESTAMP WITH TIME ZONE '2026-01-02 00:00:00+00',
     TIMESTAMP WITH TIME ZONE '2026-01-02 00:01:00+00');

--rollback DELETE FROM employee_events WHERE event_id = 'test-event-status-0001';
--rollback DELETE FROM employee_event_outbox WHERE event_id = 'test-event-created-0001';
--rollback DELETE FROM employees WHERE id IN (9021, 9022) AND email IN ('employee.active@example.test', 'employee.inactive@example.test');
--rollback DELETE FROM positions WHERE id IN (9011, 9012, 9013) AND title IN ('Developer Test', 'Analyst Test', 'Architect Test');
--rollback DELETE FROM departments WHERE id = 9001 AND cost_center_code = 'DEPT-TEST-001';
