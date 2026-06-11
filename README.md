# SpaceTravel

Навчальний бекенд бронювання міжпланетних квитків: клієнти купують квитки на перельоти між планетами. Чистий Hibernate ORM без Spring, in-memory БД H2, схема — через міграції Flyway.

## Стек

- Java 17 (компілюється з `--release 17`, запускається на будь-якому JDK 17+)
- Gradle 9 (Groovy DSL), плагіни `java` + `application`
- Hibernate ORM 6.4.4.Final (`jakarta.persistence`)
- H2 2.2.224 (in-memory)
- Flyway 9.22.3 (підтримка H2 вбудована в core; у Flyway 10+ її винесено в окремі модулі)
- SLF4J Simple 2.0.13
- JUnit 5.10.2

## Ключові рішення

- **Схемою володіє виключно Flyway.** Hibernate працює з `hibernate.hbm2ddl.auto=none` — лише мапить сутності, нічого не створює і не валідує. Міграції лежать у `src/main/resources/db/migration` (V1 — схема, V2 — початкові дані) і запускаються **програмно** через `Database.migrate(url)`, а не Gradle-плагіном — інакше плагін не поділив би in-memory БД із застосунком.
- **`DB_CLOSE_DELAY=-1` в JDBC URL обов'язковий.** Без нього H2 знищує in-memory базу після закриття останнього з'єднання, і Hibernate (окреме з'єднання після Flyway) побачив би порожню БД.
- **Усі мітки часу — в UTC.** Колонка `created_at` — простий `TIMESTAMP`; на полі `Instant createdAt` стоїть `@JdbcTypeCode(SqlTypes.TIMESTAMP)` (інакше Hibernate 6 мапив би `Instant` як `TIMESTAMP WITH TIME ZONE`), а `hibernate.jdbc.time_zone=UTC` гарантує запис і читання саме в UTC.
- **Конфігурація Hibernate — програмна** (`HibernateUtil.buildSessionFactory(jdbcUrl)`), без `hibernate.cfg.xml`. URL передається параметром, тому тести піднімають власні ізольовані БД (`TestDatabase.startFor(...)`).
- **Транзакції — лише через `sessionFactory.inTransaction(...)` / `fromTransaction(...)`** (Hibernate 6.3+): сесії не відкриваються вручну, відкат на RuntimeException автоматичний.
- **Валідація квитків у сервісі:** null або незбережена сутність → `InvalidEntityException`; відсутній у БД id → `RecordNotFoundException`.
- У seed-даних (V2) id клієнтів і квитків не вказуються явно — явні значення не зсувають лічильник IDENTITY у H2, і наступні `persist` падали б з конфліктом первинного ключа.

## Структура

```
src/main/java/com/spacetravel/
  Main.java                 — демо CRUD + 4 перевірки валідації квитка ([OK]/[FAIL])
  config/                   — Database (Flyway), HibernateUtil (SessionFactory)
  entity/                   — Client, Planet, Ticket
  exception/                — InvalidEntityException, RecordNotFoundException
  service/                  — ClientCrudService, PlanetCrudService, TicketCrudService
src/main/resources/db/migration/ — V1__create_db.sql, V2__populate_db.sql
src/test/java/com/spacetravel/   — тести сервісів (окрема H2-БД на тест-клас)
```

## Запуск

```bash
./gradlew run    # міграції + демонстрація CRUD і валідації
./gradlew test   # JUnit-тести
```
