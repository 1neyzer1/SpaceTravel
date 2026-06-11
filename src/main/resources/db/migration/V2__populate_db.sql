-- Початкові дані.
-- ВАЖЛИВО: id у client та ticket НЕ вказуємо явно — явні значення не зсувають лічильник
-- IDENTITY у H2, і наступний persist упав би з конфліктом первинного ключа.

INSERT INTO planet (id, name) VALUES
    ('EAR',  'Earth'),
    ('MARS', 'Mars'),
    ('VEN',  'Venus'),
    ('JUP',  'Jupiter'),
    ('SAT',  'Saturn');

-- Клієнти отримають id 1..10 від лічильника IDENTITY
INSERT INTO client (name) VALUES
    ('Taras Shevchenko'),
    ('Lesia Ukrainka'),
    ('Ivan Franko'),
    ('Mykhailo Kotsiubynsky'),
    ('Olha Kobylianska'),
    ('Hryhorii Skovoroda'),
    ('Vasyl Stus'),
    ('Lina Kostenko'),
    ('Mykola Hohol'),
    ('Solomiia Krushelnytska');

-- Фіксовані UTC-літерали; client_id покриває 1..10; скрізь from_planet_id != to_planet_id
INSERT INTO ticket (created_at, client_id, from_planet_id, to_planet_id) VALUES
    (TIMESTAMP '2026-01-05 08:30:00', 1,  'EAR',  'MARS'),
    (TIMESTAMP '2026-01-12 14:15:00', 2,  'MARS', 'EAR'),
    (TIMESTAMP '2026-01-20 09:45:00', 3,  'EAR',  'VEN'),
    (TIMESTAMP '2026-01-28 18:00:00', 4,  'VEN',  'JUP'),
    (TIMESTAMP '2026-02-03 11:20:00', 5,  'JUP',  'SAT'),
    (TIMESTAMP '2026-02-10 06:05:00', 6,  'SAT',  'EAR'),
    (TIMESTAMP '2026-02-17 21:40:00', 7,  'MARS', 'JUP'),
    (TIMESTAMP '2026-02-24 13:10:00', 8,  'VEN',  'EAR'),
    (TIMESTAMP '2026-03-02 16:55:00', 9,  'JUP',  'MARS'),
    (TIMESTAMP '2026-03-09 07:25:00', 10, 'SAT',  'VEN');
