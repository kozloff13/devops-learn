
Правила зависимостей:
- `controller` → `service` → `repository` → `entity`.
- `controller` **не должен** напрямую зависеть от `repository` или `entity` (только через DTO и сервисный слой).
- DTO не должны содержать бизнес-логику.

## 4. Команды сборки и запуска (Gradle)

| Действие                                     | Команда                                                          |
|----------------------------------------------|------------------------------------------------------------------|
| Полная проверка (компиляция + тесты)         | `./gradlew clean build`                                          |
| Только тесты                                 | `./gradlew test`                                                 |
| Запуск приложения (локально)                 | `./gradlew bootRun --args='--spring.profiles.active=local'`     |
| Сборка исполняемого jar                      | `./gradlew bootJar`                                              |
| Прогон одного теста                          | `./gradlew test --tests "Полное.Имя.КлассаТеста"`                |
| Прогон одного метода                         | `./gradlew test --tests "Полное.Имя.КлассаТеста.метод"`          |
| Просмотр дерева зависимостей                 | `./gradlew dependencies`                                         |

Перед сдачей задачи агент обязан выполнить `./gradlew clean build` и сообщить результат.

Особенности Gradle-конфигурации:
- Версии зависимостей управляются через Spring Boot Gradle Plugin (`io.spring.dependency-management`) и BOM; не хардкодить версии Spring-зависимостей в `build.gradle(.kts)`.
- Файл сборки — `build.gradle.kts` (Kotlin DSL). Если в проекте используется `build.gradle` (Groovy DSL), следовать существующему стилю и не переводить один в другой без явного указания.
- Зависимости добавлять через `implementation(...)`, `testImplementation(...)`; `compileOnly` использовать только для Lombok (`compileOnly` + `annotationProcessor`).

## 5. Соглашения по коду

### Lombok
- В `build.gradle.kts` Lombok должен быть подключён как:
  ```kotlin
  compileOnly("org.projectlombok:lombok")
  annotationProcessor("org.projectlombok:lombok")
- Для сущностей и DTO использовать `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor` — по ситуации.
- Для сервисов и контроллеров — `@RequiredArgsConstructor` для внедрения зависимостей через конструктор.
- **Не** писать явные геттеры/сеттеры, если они уже генерируются Lombok.

### Именование
- Классы: `PascalCase`, суффиксы по слоям (`UserController`, `UserService`, `UserRepository`).
- Методы и поля: `camelCase`.
- Константы: `UPPER_SNAKE_CASE`.
- REST-эндпоинты: существительные во множественном числе (`/api/v1/users`), версионирование через путь.

### Общие правила
- Минимальные изменения: не рефакторить код, не связанный с задачей.
- Не добавлять новые зависимости без явной необходимости; если зависимость нужна, обосновать в PR/сообщении.
- Использовать `record` для неизменяемых DTO, где это уместно (Java 21).

## 6. Работа с базой данных

### Flyway
- Каталог миграций: `src/main/resources/db/migration`.
- Именование: `V{версия}__{краткое_описание}.sql`, например `V1__create_users_table.sql`, `V2__add_email_index.sql`.
- **Запрещено** изменять уже применённые миграции. Для исправлений создавать новую миграцию.
- Одна миграция — одно логическое изменение (одна таблица/один индекс/одно ограничение). Не смешивать несвязанные изменения в одном файле. [reference:5]

### PostgreSQL
- Локальная БД (профиль `local`): порт `5432`, схема `public`, имя БД `learn`.
- В коде не хардкодить учётные данные; использовать переменные окружения или `application.properties`.
- При написании запросов учитывать особенности PostgreSQL 18 (например, `RETURNING`, `JSONB`, секционирование — только при необходимости).

## 7. Тестирование

- Фреймворк: JUnit 5 + Spring Boot Test.
- Для тестов, затрагивающих БД, использовать **Testcontainers** с образом PostgreSQL 18. Не подменять репозитории моками, если тестируется реальное взаимодействие с БД. [reference:6]
- Юнит-тесты сервисов — с моками зависимостей (Mockito).
- Интеграционные тесты контроллеров — `@WebMvcTest` или `@SpringBootTest` + `MockMvc`.
- Тестовые классы размещать зеркально структуре `src/main/java` в `src/test/java`.

## 8. Запреты и ограничения (do not touch)

- **Не изменять** `application-prod.properties` и другие production-конфигурации без явного указания.
- **Не редактировать** уже применённые Flyway-миграции.
- **Не использовать** `RestTemplate` / `TestRestTemplate` — использовать `RestClient` / `RestTestClient`.
- **Не удалять** и не переименовывать существующие публичные API-эндпоинты без согласования.
- **Не коммитить** секреты, пароли, токены и реальные строки подключения.
- **Не запускать** `git reset --hard`, `git push --force` и другие деструктивные операции без явного разрешения.

## 9. Полезные ссылки

- Spring Boot 4.2 Release Notes: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes
- Flyway Documentation: https://documentation.red-gate.com/flyway
- PostgreSQL 18 Documentation: https://www.postgresql.org/docs/18/
- AGENTS.md specification: https://agents.md