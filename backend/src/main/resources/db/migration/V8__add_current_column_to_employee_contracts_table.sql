ALTER TABLE employee_contracts
    ADD COLUMN current BOOLEAN NOT NULL DEFAULT false;

CREATE UNIQUE INDEX uk_employee_contracts_one_current
    ON employee_contracts (employee_id) WHERE current = true;