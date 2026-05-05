-- Seed Reference Data: Departments
INSERT INTO departments (name)
VALUES ('Engineering'),
       ('Product'),
       ('Design'),
       ('Human Resources'),
       ('Finance'),
       ('Marketing'),
       ('Sales'),
       ('Customer Support'),
       ('IT'),
       ('Operations'),
       ('Administration') ON CONFLICT (name) DO NOTHING;

-- Seed Reference Data: Offices
INSERT INTO offices (name, city)
VALUES ('Lisbon Office', 'Lisbon'),
       ('Porto Office', 'Porto'),
       ('London Office', 'London'),
       ('Berlin Office', 'Berlin'),
       ('Madrid Office', 'Madrid'),
       ('Paris Office', 'Paris'),
       ('Amsterdam Office', 'Amsterdam'),
       ('New York Hub', 'New York') ON CONFLICT (name) DO NOTHING;


INSERT INTO contract_policies (contract_type, duration_months, notice_period_days, created_at, created_by, updated_at,
                               updated_by)
VALUES ('FIXED_TERM', 6, 15, now(), 'SYSTEM', now(), 'SYSTEM'),
       ('FIXED_TERM', 12, 30, now(), 'SYSTEM', now(), 'SYSTEM'),
       ('INTERNSHIP', 6, 15, now(), 'SYSTEM', now(), 'SYSTEM'),
       ('PERMANENT', NULL, NULL, now(), 'SYSTEM', now(), 'SYSTEM');
