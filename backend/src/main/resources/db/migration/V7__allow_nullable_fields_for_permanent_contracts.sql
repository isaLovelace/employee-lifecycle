ALTER TABLE contract_policies
    ALTER COLUMN duration_months DROP NOT NULL,
    ALTER COLUMN notice_period_days DROP NOT NULL;

ALTER TABLE employee_contracts
    ALTER COLUMN end_date DROP NOT NULL,
    ALTER COLUMN notice_period_days DROP NOT NULL;

ALTER TABLE contract_policies
    ADD CONSTRAINT chk_contract_policies_duration_notice_by_type
        CHECK (
            (
                contract_type = 'PERMANENT'
                    AND duration_months IS NULL
                    AND notice_period_days IS NULL
            )
                OR
            (
                contract_type <> 'PERMANENT'
                    AND duration_months IS NOT NULL
                    AND duration_months > 0
                    AND notice_period_days IS NOT NULL
                    AND notice_period_days > 0
            )
        );


ALTER TABLE employee_contracts
    ADD CONSTRAINT chk_employee_contracts_dates_notice
        CHECK (
            (
                end_date IS NULL
                    AND notice_period_days IS NULL
            )
                OR
            (
                end_date IS NOT NULL
                    AND notice_period_days IS NOT NULL
                    AND notice_period_days > 0
            )
        );