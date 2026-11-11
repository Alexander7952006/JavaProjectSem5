Запуск:
1) Установить JDK 21+ и PostgreSQL (порт 5432, пользователь postgres, пароль postgres)
2) Создать пустую базу: CREATE DATABASE students_db
3) Запустить StudentApplication (или ./mvnw spring-boot:run)
4) Открыть http://localhost:8080/

Таблицы и тестовые данные создаются автоматически при первом запуске. Параметры подключения к БД: src/main/resources/application.yml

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
