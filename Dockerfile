# Берётся образ, в котором уже есть Maven и Java 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Копируются файлы Maven-конфигурации и загружаются зависимости проекта
COPY pom.xml lombok.config ./
RUN mvn -B -q dependency:go-offline

# Копируется исходный код и выполняется сборка приложения
COPY src ./src
RUN mvn -B -q package -DskipTests


#Здесь берётся более лёгкий образ, содержащий только Java Runtime Environment
FROM eclipse-temurin:21-jre
WORKDIR /app

# Из первого этапа копируется собранный JAR-файл
COPY --from=build /build/target/student-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
