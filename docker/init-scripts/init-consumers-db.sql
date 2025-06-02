-- Цей файл буде виконаний автоматично при створенні контейнера
-- Він дублює Flyway міграції для випадку якщо сервіси запускаються окремо

-- Створення схеми якщо потрібно
CREATE SCHEMA IF NOT EXISTS public;

-- Надання прав
GRANT ALL PRIVILEGES ON SCHEMA public TO consumers_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO consumers_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO consumers_user;

