# 1. Start with a base image that has Java 17 installed
FROM eclipse-temurin:17-jdk-alpine

# 2. Create a directory inside the container for our app
WORKDIR /app

# 3. Copy the .jar file we just built into the container
# NOTE: If your jar has a different name in the target folder, update the first part of this line!
COPY target/SpringRestAPI-0.0.1-SNAPSHOT.jar app.jar

# 4. Expose the port your Spring Boot app uses
EXPOSE 8080

# 5. Tell Docker the command to run when the container starts
ENTRYPOINT ["java", "-jar", "app.jar"]