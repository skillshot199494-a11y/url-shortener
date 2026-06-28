# URL Shortener

Небольшой REST API на Spring Boot для создания коротких ссылок, редиректа по короткому коду и просмотра статистики переходов.

## Возможности

- Создание короткой ссылки для `http://` или `https://` URL.
- Поддержка пользовательского короткого кода.
- Редирект с короткой ссылки на оригинальный адрес.
- Подсчет переходов по короткой ссылке.
- Получение статистики по коду ссылки.

## Технологии

- Java 17
- Spring Boot 4.1.0
- Spring Web
- Maven
- JUnit / Spring Boot Test

## Структура проекта

```text
src/main/java/ru/kot9/urlshortener/
  CreateShortUrlRequest.java      DTO запроса на создание ссылки
  ShortLink.java                  Модель короткой ссылки
  UrlController.java              REST-контроллер
  UrlService.java                 Бизнес-логика
  UrlShortenerApplication.java    Точка входа приложения

src/main/resources/
  application.properties          Конфигурация приложения
```

## Запуск

Из корня проекта:

```powershell
.\mvnw.cmd spring-boot:run
```

После запуска приложение будет доступно по адресу:

```text
http://localhost:8080
```

## Запуск тестов

```powershell
.\mvnw.cmd test
```

## API

### Создать короткую ссылку

```http
POST /api/links
Content-Type: application/json
```

Минимальный запрос:

```json
{
  "originalUrl": "https://example.com"
}
```

Запрос с пользовательским кодом:

```json
{
  "originalUrl": "https://example.com",
  "customCode": "example"
}
```

Успешный ответ:

```json
{
  "code": "example",
  "shortUrl": "http://localhost:8080/api/links/example",
  "originalUrl": "https://example.com"
}
```

Возможные ошибки:

```json
{
  "error": "Original URL is required"
}
```

```json
{
  "error": "Original URL must start with http:// or https://"
}
```

```json
{
  "error": "Code already exists"
}
```

### Перейти по короткой ссылке

```http
GET /api/links/{code}
```

Пример:

```text
http://localhost:8080/api/links/example
```

Если код найден, сервер выполнит редирект на оригинальный URL и увеличит счетчик переходов.

Если код не найден, вернется статус `404` и текст:

```text
Link not found
```

### Получить статистику

```http
GET /api/links/{code}/stats
```

Пример:

```text
http://localhost:8080/api/links/example/stats
```

Успешный ответ:

```json
{
  "code": "example",
  "originalUrl": "https://example.com",
  "clicks": 3
}
```

Если ссылка не найдена:

```json
{
  "error": "Link not found"
}
```

## Примеры через PowerShell

Создать ссылку:

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/links" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"originalUrl":"https://example.com","customCode":"example"}'
```

Открыть короткую ссылку в браузере:

```powershell
Start-Process "http://localhost:8080/api/links/example"
```

Получить статистику:

```powershell
Invoke-RestMethod "http://localhost:8080/api/links/example/stats"
```

## Ограничения текущей версии

- Данные хранятся в памяти приложения, поэтому после перезапуска все ссылки исчезают.
- Базовый URL в ответе пока жестко задан как `http://localhost:8080`.
- Проверка URL минимальная: приложение проверяет только начало строки `http://` или `https://`.
- Нет постоянной базы данных и миграций.
- Тесты пока проверяют только запуск Spring-контекста.

## Что можно улучшить дальше

- Добавить базу данных, например H2 для разработки или PostgreSQL для реального запуска.
- Подключить Spring Data JPA.
- Добавить валидацию через `jakarta.validation`.
- Сделать глобальную обработку ошибок через `@ControllerAdvice`.
- Вынести базовый URL в `application.properties`.
- Добавить интеграционные тесты для всех API endpoints.
- Добавить Dockerfile и docker-compose.
