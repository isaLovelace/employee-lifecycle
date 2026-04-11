ALTER TABLE employee_status_history
    ALTER COLUMN reason_code SET NOT NULL,
    DROP CONSTRAINT chk_employee_status_history_reason_code,
    ADD CONSTRAINT chk_employee_status_history_reason_code
                                             CHECK (
                                                    reason_code IN ('HIRED',
                                                                                        'PROVISIONING_COMPLETED',
                                                                                        'ON_LEAVE',
                                                                                        'SICK_LEAVE',
                                                                                        'SUSPENSION',
                                                                                        'RETURNED_TO_ACTIVE',
                                                                                        'RESIGNATION',
                                                                                        'MUTUAL_AGREEMENT',
                                                                                        'END_OF_CONTRACT',
                                                                                        'OTHER'
                                                     )
                                                 );