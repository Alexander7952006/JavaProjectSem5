Запуск:
1) Установить JDK 21+ и PostgreSQL (порт 5432, пользователь postgres, пароль postgres)
2) Создать пустую базу: CREATE DATABASE students_db
3) Запустить StudentApplication (или ./mvnw spring-boot:run)
4) Открыть http://localhost:8080/

Таблицы и тестовые данные создаются автоматически при первом запуске. Параметры подключения к БД: src/main/resources/application.yml

Логи
Пишутся в консоль и в logs/student.log, предупреждения и ошибки дополнительно в logs/student-error.log.
Старые файлы архивируются в logs/archive (хранятся 30 дней). Уровни логирования задаются в application.yml.

Миграции БД (Flyway)
Схемой БД управляет Flyway: при старте приложения он применяет SQL-скрипты из
src/main/resources/db/migration, Hibernate только проверяет схему (ddl-auto: validate).
Чтобы изменить схему, добавьте новый файл V<номер>__<описание>.sql (например V2__add_student_group.sql).
Уже применённые миграции не редактируйте: Flyway проверяет их контрольные суммы.
Если БД была создана раньше, через ddl-auto: update, при первом запуске она помечается
версией 1 (baseline) без повторного создания таблиц.

Запуск через Docker
docker compose up -d --build
Поднимаются два контейнера: PostgreSQL (снаружи доступен на порту 5433) и приложение (http://localhost:8080/).
Логи приложения пишутся в папку logs проекта. Остановить: docker compose down (с удалением данных БД: docker compose down -v).

Swagger
Документация API: http://localhost:8080/swagger-ui/index.html
Чтобы вызывать защищённые методы, получите токен через POST /api/v1/auth/login, нажмите Authorize и вставьте его.

Тестовые пользователи

Email	                     Пароль	              Возможности
teacher@example.com	         teacher	          просмотр студентов
admin@example.com	         admin	              студенты: добавление, изменение, удаление
superadmin@example.com	     superAdmin	          управление пользователями

Запуск тестов и проверка покрытия (JaCoCo, минимум 70%)
Двойной клик по run-tests.bat (или в терминале: ./mvnw clean verify).
Если путь к проекту содержит кириллицу или пробелы и JVM тестов падает с
"processing of -javaagent failed" - используйте run-tests.bat: он собирает
проект в C:\student-build с репозиторием Maven в C:\m2repo.
Отчёт о покрытии: target/site/jacoco/index.html
