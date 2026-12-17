# Media Portal
Spring Boot 4.2.0 приложение для управления медиаконтентом: статьи, видео, подкасты с эпизодами и комментарии к контенту.
## Требования
- **Java 21**
- **Docker** и **Docker Compose**
- **Maven Wrapper** (`./mvnw`, `mvnw.cmd`) — отдельная установка Maven не требуется
## Запуск
### В Docker (рекомендуется)
```bash
docker compose up --build -d
```
Приложение запустится на порту **8080**, PostgreSQL — на порту **5433**, MongoDB — на порту **27018**.

Файл `.env` необязателен: значения по умолчанию заданы в `docker-compose.yml`. Для использования требуется переопределить пароль/порты:
- скопируйте `.env.example` в `.env`;
- отредактируйте.

Проверка статуса контейнеров:

```bash
docker compose ps
```
### Локально

```bash

# 1. Запуск PostgreSQL и MongoDB через Docker
docker compose up postgres mongo -d
# 2. Запуск приложения (Linux/macOS)
./mvnw spring-boot:run
# Windows PowerShell
.\mvnw.cmd spring-boot:run
```
## Доступные сервисы

|Сервис|Адрес|
|---|---|
|**Swagger UI**|[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)|
|**SpringDoc API**|[http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)|
|**Actuator Health**|[http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)|
|**PostgreSQL**|`localhost:5433`, БД `media_db`, пользователь `media`|
|**MongoDB**|`localhost:27018`, БД `media_portal`|

## Остановка

```bash

docker compose down          # удалить контейнеры, сохранить данные
docker compose down -v       # удалить контейнеры и volumes
```
## API

### Статьи (`/api/articles`)

|Метод|Путь|Описание|
|---|---|---|
|`POST`|`/api/articles`|Создать статью (201)|
|`GET`|`/api/articles`|Получить список с пагинацией (200)|
|`GET`|`/api/articles/{id}`|Получить статью по ID (200)|
|`PUT`|`/api/articles/{id}`|Обновить статью (200)|
|`DELETE`|`/api/articles/{id}`|Удалить статью (204)|

### Видео (`/api/videos`)

|Метод|Путь|Описание|
|---|---|---|
|`POST`|`/api/videos`|Создать видео (201)|
|`GET`|`/api/videos`|Получить список с пагинацией (200)|
|`GET`|`/api/videos/{id}`|Получить видео по ID (200)|
|`PUT`|`/api/videos/{id}`|Обновить видео (200)|
|`DELETE`|`/api/videos/{id}`|Удалить видео (204)|

### Подкасты (`/api/podcasts`)

|Метод|Путь|Описание|
|---|---|---|
|`POST`|`/api/podcasts`|Создать подкаст (201)|
|`GET`|`/api/podcasts`|Получить список с пагинацией (200)|
|`GET`|`/api/podcasts/{id}`|Получить подкаст с эпизодами (200)|
|`PUT`|`/api/podcasts/{id}`|Обновить подкаст (200)|
|`DELETE`|`/api/podcasts/{id}`|Удалить подкаст (204)|

### Эпизоды (`/api/podcasts/{podcastId}/episodes`)

|Метод|Путь|Описание|
|---|---|---|
|`POST`|`/api/podcasts/{id}/episodes`|Добавить эпизод (201)|
|`GET`|`/api/podcasts/{id}/episodes`|Получить список эпизодов (200)|
|`PUT`|`/api/podcasts/{podcastId}/episodes/{episodeId}`|Обновить эпизод (200)|
|`DELETE`|`/api/podcasts/{podcastId}/episodes/{episodeId}`|Удалить эпизод (200)|

### Комментарии (`/api/comments`, MongoDB)

|Метод|Путь|Описание|
|---|---|---|
|`POST`|`/api/comments`|Создать корневой комментарий (201)|
|`POST`|`/api/comments/{parentId}/replies`|Добавить ответ на комментарий (201)|
|`GET`|`/api/comments?contentId={id}&contentType={type}`|Получить дерево комментариев (200)|

Поддерживаемые `contentType`: `ARTICLE`, `VIDEO`, `PODCAST`.  
Комментарии хранятся в MongoDB в единой коллекции `comments`; вложенность задаётся полем `parentId`, а произвольные данные — полем `metadata`.

Для ответа `contentId` и `contentType` наследуются от родительского комментария на сервере — клиент не может привязать ответ к другому контенту.

## Демонстрационный сценарий

### 1. Создать статью

```bash

curl -X POST http://localhost:8080/api/articles \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Первая статья",
    "text": "Привет, мир!",
    "author": "Админ",
    "publishedAt": "2026-01-01T10:00:00"
  }'
```
### 2. Создать видео

```bash

curl -X POST http://localhost:8080/api/videos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Мой первый ролик",
    "url": "https://example.com/video.mp4",
    "durationSeconds": 120
  }'
```
### 3. Создать подкаст и добавить эпизод

```bash

# Создаём подкаст
curl -X POST http://localhost:8080/api/podcasts \
  -H "Content-Type: application/json" \
  -d '{"title": "Tech Talk"}'
# Добавляем эпизод (замените {id} на ID подкаста из ответа)
curl -X POST http://localhost:8080/api/podcasts/{id}/episodes \
  -H "Content-Type: application/json" \
  -d '{
    "number": 1,
    "title": "Первый выпуск",
    "audioUrl": "https://example.com/episode1.mp3",
    "durationSeconds": 1800
  }'
```
### 4. Добавить комментарий, ответ и вложенный ответ

```bash

# Корневой комментарий к статье (замените {articleId} на ID статьи из шага 1)
curl -X POST http://localhost:8080/api/comments \
  -H "Content-Type: application/json" \
  -d '{
    "contentId": {articleId},
    "contentType": "ARTICLE",
    "author": "Иван",
    "text": "Отличная статья",
    "metadata": {"source": "demo", "rating": 5}
  }'
# Ответ на комментарий (замените {commentId} на ID созданного комментария)
curl -X POST http://localhost:8080/api/comments/{commentId}/replies \
  -H "Content-Type: application/json" \
  -d '{
    "author": "Петр",
    "text": "Согласен",
    "metadata": {"source": "demo"}
  }'
# Вложенный ответ (замените {replyId} на ID ответа)
curl -X POST http://localhost:8080/api/comments/{replyId}/replies \
  -H "Content-Type: application/json" \
  -d '{
    "author": "Мария",
    "text": "Поддерживаю",
    "metadata": {"source": "demo"}
  }'
# Получить дерево комментариев для статьи
curl "http://localhost:8080/api/comments?contentId={articleId}&contentType=ARTICLE"
```
GET возвращает массив корневых комментариев; у каждого узла есть `replies`, содержащий следующий уровень вложенности.

## Postman

Коллекции для эндпоинтов:

```text
postman/media-portal.postman_collection.json
postman/media-portal-comments.postman_collection.json
```

Импорт в Postman: **File → Import → выбрать файл коллекции**.

Для коллекции комментариев: сначала создать корневой комментарий, затем перенести его `id` в переменную `commentId`; после создания ответа перенести его `id` в `replyId`.

## Тестирование

### Запуск всех тестов

```bash

./mvnw test
```
Windows PowerShell:

```powershell

.\mvnw.cmd test
```
### Только модульные тесты

```bash

./mvnw test -Dtest=*ServiceTest
```
### Только интеграционные тесты

```bash

./mvnw test -Dtest=*ControllerIntegrationTest
```

Всего в проекте **51 тест**: модульные тесты сервисов, интеграционные тесты контроллеров, тесты связи Podcast/Episode и контекстный тест приложения.

> **Важно:** интеграционные тесты используют Testcontainers (PostgreSQL и MongoDB). Если Docker не запущен, они автоматически пропускаются благодаря `@Testcontainers(disabledWithoutDocker = true)`, а модульные тесты и сборка при этом проходят.

## Архитектура

### Стек

- **Backend:** Spring Boot 4.2.0 / Java 21
    
- **PostgreSQL 16:** статьи, видео, подкасты, эпизоды (JPA + Flyway)
    
- **MongoDB 7:** комментарии (единая коллекция `comments`: `contentId`, `contentType`, `parentId`, `metadata`)
    
- **API Docs:** SpringDoc OpenAPI (Swagger UI)
    
- **Actuator:** Spring Boot Actuator для health-check
    
- **Тесты:** JUnit 5, Mockito, Testcontainers
    
- **CI:** GitHub Actions (`.github/workflows/ci.yml`)

### Структура пакетов

text

ru.urfu.media_portal
├── controller    # REST-контроллеры
├── service       # Сервисный слой
├── repository    # Репозитории JPA и MongoDB
├── dto           # DTO (Request/Response)
├── mapper        # Мапперы
├── entity        # JPA-сущности
├── document      # MongoDB-документы (Comment, ContentType)
├── config        # Конфигурация (MongoAuditingConfiguration)
├── exception     # Обработка ошибок
└── MediaPortalApplication

### Данные

- **PostgreSQL:** статьи, видео, подкасты, эпизоды; структура БД создаётся миграциями Flyway в `src/main/resources/db/migration`.
    
- **MongoDB:** комментарии; гибкая схема обеспечивается полем `metadata`и вложенными ответами через `parentId`.

## Обработка ошибок

- `ResourceNotFoundException` → **404 Not Found**
    
- `MethodArgumentNotValidException` (ошибки `@Valid`) → **400 Bad Request**
    
- `HttpMessageNotReadableException` (некорректный JSON) → **400 Bad Request**
    
- `InvalidRequestException` → **400 Bad Request**
    
- `DataIntegrityViolationException` (нарушение ограничений БД) → **409 Conflict** без раскрытия SQL

## Миграции

Схема PostgreSQL создаётся только миграциями Flyway:

```text
src/main/resources/db/migration/V1__init_schema.sql
```

Приложение настроено на `spring.jpa.hibernate.ddl-auto=validate` и успешно запускается на пустой базе данных после применения миграций.