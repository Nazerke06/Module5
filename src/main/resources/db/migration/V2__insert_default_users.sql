INSERT INTO users (id, username, password, role)
VALUES (1, 'Nurtas', crypt('password', gen_salt('bf', 10)), 'USER'),
       (2, 'Nazerke', crypt('password', gen_salt('bf', 10)), 'USER'),
       (3, 'Aidos', crypt('password', gen_salt('bf', 10)), 'MANAGER')
ON CONFLICT (username) DO NOTHING;

SELECT setval(pg_get_serial_sequence('users', 'id'), (SELECT COALESCE(MAX(id), 0) FROM users));

