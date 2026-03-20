# user-service (To Do List)

Сервис отвечает за логин пользователя и выдачу JWT (RSA, RS256).

## Запуск

```bash
docker compose up --build
```

После запуска сервис доступен на `http://localhost:8083`.

## Дефолтные пользователи

Пользователи создаются через Flyway при старте приложения (таблица `users`).

- `Nurtas` / `password` / `USER`
- `Nazerke` / `password` / `USER`
- `Aidos` / `password` / `MANAGER`

Пароли в БД хранятся как BCrypt-хэш (генерируются через `pgcrypto`).

## API

### Логин

`POST /api/users/login`

```json
{
  "username": "Nurtas",
  "password": "password"
}
```

Ответ:

```json
{
  "token": "eyJhbGciOiJSUzI1NiJ9..."
}
```

JWT содержит claims:

- `sub`: username
- `userId`: id пользователя
- `role`: роль пользователя
- `iat`: время выдачи
- `exp`: срок действия

## Ключи JWT

Ключи лежат в файлах и подключаются через `application.yml`:

- `src/main/resources/keys/private.pem`
- `src/main/resources/keys/public.pem`

Для переопределения используйте переменные окружения:

- `JWT_PRIVATE_KEY_LOCATION` (например `file:/run/secrets/jwt-private.pem`)
- `JWT_PUBLIC_KEY_LOCATION`
- `JWT_TTL` (например `PT1H`)

## Тесты и покрытие

```bash
./mvnw test
./mvnw verify
```

Jacoco check настроен на минимум `0.70` по `INSTRUCTION` покрытию.

