
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar app.jar

ENV REG_NO=FA23BSE085

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
