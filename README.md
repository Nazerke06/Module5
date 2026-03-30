# To Do List & Auth Service

Этот модуль реализует микросервис задач и управления пользователями на Java 21 + Spring Boot 3.x.

## Что реализовано по ТЗ

- **User Management**: Регистрация, логин и смена пароля.
- **JWT Issuer**: Генерация токенов через RSA (Nimbus JOSE).
- **PostgreSQL**: Хранение задач и пользователей (JPA.
- **Flyway**: Миграция таблиц `users` (с поддержкой расширения `pgcrypto`) и `tasks`.
- **Spring Security**: Защита эндпоинтов и хеширование паролей через `BCrypt`.

## Настройка JWT

Для работы подписи используются RSA ключи:
- **Приватный ключ**: `src/main/resources/keys/private.pem` (для подписи при логине).
- **Публичный ключ**: `src/main/resources/keys/public.pem` (для проверки подписи).

**Обязательные claims в токене:**
- `sub`: username пользователя.
- `userId`: уникальный идентификатор из БД.
- `role`: роль пользователя (`USER` или `MANAGER`).
- `exp`: время истечения (настраивается через `jwt.ttl`).

---

## API: Управление пользователями

Все эндпоинты этой группы доступны по префиксу `/api/users`.

### 1. Регистрация
`POST /api/users/register`
- Создает нового пользователя с ролью `USER`.
- Пароль хешируется перед сохранением в БД.

### 2. Аутентификация (Login)
`POST /api/users/login` 
- Проверяет `username` и `password`.
- Возвращает JSON с полем `token`.

### 3. Смена пароля
`POST /api/users/change-password`
- Требует `username`, `oldPassword` (для проверки) и `newPassword`.
- Обновляет дату в поле `updated_at`.

---

## База данных и миграции

Используется PostgreSQL. Начальные данные создаются через Flyway:
- `V1`: Создание таблицы `users`.
- `V2`: Вставка дефолтных пользователей (`Nurtas`, `Nazerke`, `Aidos`) с использованием `crypt`.
- `V3`: Добавление полей `created_at` и `updated_at`.

## Запуск и тесты

1. **Docker Compose**:
   ```bash
   docker compose up --build
   ```
2. **Тесты**:
   ```bash
   mvn test
   ```
