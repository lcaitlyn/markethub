# MarketHub

Учебный маркетплейс на Spring Boot: каталог, корзина, checkout с идемпотентностью
и резервом стока, оплата (заглушка), автоматическое протухание заказов,
кабинет продавца, статический SPA-фронтенд.

## Быстрый старт (Docker)

Нужен только Docker. Из корня проекта:

```bash
docker compose up --build
```

Открыть http://localhost:8080 — поднимутся приложение, PostgreSQL и Redis,
схема БД и категории создадутся автоматически.

Остановить: `docker compose down` (данные БД сохранятся в volume).
Снести вместе с данными: `docker compose down -v`.

## Локальная разработка (без Docker)

Нужны локальные PostgreSQL (localhost:5432, postgres/postgres) и Redis (localhost:6379):

```bash
./mvnw spring-boot:run
```

Параметры подключения можно переопределить переменными окружения:
`DB_URL`, `DB_USER`, `DB_PASSWORD`, `REDIS_HOST`, `REDIS_PORT`.

## Тесты

```bash
./mvnw test
```

## Ручное тестирование API

Файл `test.http` (IntelliJ HTTP Client) — полный сценарий: регистрация, товары,
корзина, checkout, оплата, отмена, идемпотентность.
Swagger UI: http://localhost:8080/swagger-ui.html
