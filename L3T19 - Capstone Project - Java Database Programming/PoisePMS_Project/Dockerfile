FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY PoisePMS.java .
COPY mariadb-java-client-3.5.8.jar .

RUN javac -cp ".:mariadb-java-client-3.5.8.jar" -d . PoisePMS.java

CMD ["java", "-cp", ".:mariadb-java-client-3.5.8.jar", "PoisePMS"]
