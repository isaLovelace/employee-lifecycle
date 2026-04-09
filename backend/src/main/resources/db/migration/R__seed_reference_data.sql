-- Seed Reference Data: Departments
INSERT INTO departments (name)
VALUES
    ('Engineering'),
    ('Product'),
    ('Design'),
    ('Human Resources'),
    ('Finance'),
    ('Marketing'),
    ('Sales'),
    ('Customer Support'),
    ('IT'),
    ('Operations'),
    ('Administration')
    ON CONFLICT (name) DO NOTHING;

-- Seed Reference Data: Offices
INSERT INTO offices (name, city)
VALUES
    ('Lisbon Office', 'Lisbon'),
    ('Porto Office', 'Porto'),
    ('London Office', 'London'),
    ('Berlin Office', 'Berlin'),
    ('Madrid Office', 'Madrid'),
    ('Paris Office', 'Paris'),
    ('Amsterdam Office', 'Amsterdam'),
    ('New York Hub', 'New York')
    ON CONFLICT (name) DO NOTHING;