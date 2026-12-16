# ---------- Этап 1: Сборка ----------
FROM maven:3.9-eclipse-temurin-21-alpine AS build

WORKDIR /app

# Копируем pom.xml и скачиваем зависимости (кэширование слоёв)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Копируем исходный код и собираем
COPY src ./src
RUN mvn clean package -DskipTests -B

# ---------- Этап 2: Запуск ----------
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Копируем собранный JAR
COPY --from=build /app/target/*.jar app.jar

# Открываем порт приложения
EXPOSE 8080

# Точка входа
ENTRYPOINT ["java", "-jar", "app.jar"]
