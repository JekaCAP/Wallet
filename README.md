# wallet-service

Сервис на Java/Spring Boot для управления балансом кошельков.

## Описание

Сервис предоставляет REST API для работы с кошельками. Основные возможности:

- Создание и изменение баланса через `POST /api/v1/wallet`.
- Получение текущего баланса через `GET /api/v1/wallets/{walletId}`.
- Атомарные операции для работы в конкурентной среде.
- Корректная обработка ошибок:
  - Кошелек не найден → HTTP 404
  - Недостаточно средств → HTTP 400
  - Некорректный JSON → HTTP 400
- Миграции базы данных через Liquibase.
- Поддержка настройки приложения и БД через переменные окружения.

## Технологический стек

- Java 17
- Spring Boot 3.2
- Spring Web, Spring Data JPA
- PostgreSQL 15
- Liquibase
- Docker + Docker Compose
- Maven
- JUnit 5 + Mockito
- Lombok

## Сборка и запуск

### 1. Клонирование репозитория
```bash
git clone https://github.com/ваш-username/wallet-app.git
cd wallet-app
```

---

### 2. Настройка переменных окружения

Создайте .env

```yaml
POSTGRES_DB=walletdb
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
APP_PORT=8080
```

---

### 3. Сборка проекта

```bash
mvn clean package
```

### 4. Запуск через Java

```bash
java -jar target/wallet-service-1.0-SNAPSHOT.jar
```

### 5. Запуск через Docker Compose

```bash
docker compose up --build
```

























--- 
