# Hotel Backoffice

Веб-приложение бэк-офиса туроператора для просмотра и редактирования карточек отелей.
Сотрудник может открыть список отелей, добавить новый отель, удалить существующий, перейти
в карточку отеля и изменить его название, описание и количество звёзд.

## Стек

- Java 17+ (проект проверен на JDK 21)
- Spring Boot 3.4.5
- Spring MVC, Thymeleaf
- Spring Data JPA, Hibernate
- PostgreSQL 15, Flyway
- Bean Validation
- springdoc-openapi (Swagger UI)
- Gradle, JUnit 5, Mockito

## Запуск

Требуются JDK 17+ и Docker с плагином Compose.

1. Запустить базу данных:

   ```bash
   docker compose up -d
   ```

   PostgreSQL будет доступен на `localhost:5433`:

   | Параметр | Значение |
   |---|---|
   | База данных | `hotel_backoffice` |
   | Пользователь | `hotel_admin` |
   | Пароль | `hotel_admin` |

2. Запустить приложение:

   ```bash
   ./gradlew bootRun
   ```

   В Windows:

   ```powershell
   .\gradlew.bat bootRun
   ```

3. Открыть в браузере `http://localhost:8080`.

При старте Flyway применяет миграции из `src/main/resources/db/migration`:
`V1__create_hotels_table.sql` создаёт таблицу `hotels`, а `V2__insert_demo_hotels.sql`
добавляет несколько демонстрационных записей.

Остановить приложение — `Ctrl+C`, остановить базу — `docker compose down`.
Полностью удалить данные базы — `docker compose down -v`.

## Тесты

```bash
./gradlew test
```

В Windows:

```powershell
.\gradlew.bat test
```

Тесты не требуют запущенных PostgreSQL и Docker: сервис проверяется через Mockito,
а контроллеры — через `@WebMvcTest` и MockMvc.

## HTML-интерфейс

| Метод | Путь | Назначение |
|---|---|---|
| GET | `/` | Список отелей, форма добавления и кнопки удаления |
| GET | `/api/v1/hotel/{id}` | Страница карточки отеля |
| POST | `/api/v1/hotel` | Создание отеля из HTML-формы |
| PUT | `/api/v1/hotel/{id}` | Обновление отеля из JavaScript карточки, тело — JSON |
| DELETE | `/api/v1/hotel/{id}` | Удаление отеля из JavaScript списка |

Создание, просмотр, обновление и удаление из браузера работают через шаблоны
`hotels.html`, `hotel.html` и `error.html`. Обновление карточки отправляется
из JavaScript методом `PUT` с `Content-Type: application/json`.

## JSON API

| Метод | Путь | Ответ |
|---|---|---|
| GET | `/api/v1/hotels` | `200 OK`, список отелей |
| GET | `/api/v1/hotels/{id}` | `200 OK`, отель; `404`, если не найден |
| POST | `/api/v1/hotels` | `201 Created`, заголовок `Location` и созданный отель |
| PUT | `/api/v1/hotels/{id}` | `200 OK`, обновлённый отель |
| DELETE | `/api/v1/hotels/{id}` | `204 No Content` |

Формат тела запроса для `POST` и `PUT`:

```json
{
  "name": "Grand Hotel Aurora",
  "description": "Современный отель в центре города с видом на набережную.",
  "stars": 5
}
```

Правила валидации:

- `name` — обязательное поле, не длиннее 150 символов;
- `description` — необязательное поле, не длиннее 5000 символов;
- `stars` — обязательное целое число от 1 до 5.

Ошибки API возвращаются в формате `application/problem+json` (`ProblemDetail`):
ошибки валидации содержат объект `errors` с сообщениями по полям, отсутствие отеля
даёт `404`, некорректный JSON или идентификатор в пути — `400`.

### Примеры запросов

```bash
# список отелей
curl http://localhost:8080/api/v1/hotels

# один отель
curl http://localhost:8080/api/v1/hotels/1

# создание
curl -i -X POST http://localhost:8080/api/v1/hotels \
  -H "Content-Type: application/json" \
  -d '{"name":"Aurora Palace","description":"Новый отель в центре города","stars":4}'

# обновление
curl -i -X PUT http://localhost:8080/api/v1/hotels/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Grand Hotel Aurora","description":"Обновлённое описание","stars":5}'

# удаление
curl -i -X DELETE http://localhost:8080/api/v1/hotels/1
```

## Swagger UI

- Документация: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Swagger описывает JSON-маршруты `/api/v1/hotels/**` и совместимые с шаблонами
маршруты `/api/v1/hotel/{id}` для `PUT` и `DELETE`.

## Конфигурация

Основные параметры находятся в `src/main/resources/application.yml`.
Порт приложения — `8080`, порт PostgreSQL на хосте — `5433`. Если порт `5433`
занят, измените его в `docker-compose.yml` и в `spring.datasource.url`.

## Структура проекта

```text
src/main/java/ru/iliya/hotelbackoffice
├── config/OpenApiConfig.java            # настройка OpenAPI
├── controller/HotelApiController.java   # REST API и JSON-маршруты шаблонов
├── controller/HotelPageController.java  # HTML-страницы и создание из формы
├── dto/HotelRequest.java                # DTO запроса с валидацией
├── dto/HotelResponse.java               # DTO ответа
├── exception/ApiExceptionHandler.java   # ProblemDetail для ошибок API
├── exception/HotelNotFoundException.java
├── model/Hotel.java                     # JPA-сущность
├── repository/HotelRepository.java      # Spring Data JPA
├── service/HotelService.java            # бизнес-логика
└── HotelBackofficeApplication.java
```
