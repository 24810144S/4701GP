Software requirement

| Component | Version or Configuration | Purpose / Notes |
|---|---|---|
| Java | Java 17 | Required by the project configuration. The JDK vendor and patch version have not been recorded. |
| Spring Boot | 4.2.0 | Declared as the parent version in `pom.xml`. |
| Maven | 3.10.1 | Maven version configured in the Maven Wrapper. |
| Maven Wrapper | 3.3.4 | Wrapper version used by `mvnw` and `mvnw.cmd`. |
| MySQL Server | 8.4.13 | Reported in the latest database dump. |
| MySQL Connector/J | Exact version not confirmed | Declared as a runtime dependency; its version is managed through the Spring Boot dependency configuration. |
| Spring Security, Spring Data JPA, Thymeleaf and Spring WebMVC | Managed by Spring Boot 4.2.0 | Included through Spring Boot starter dependencies; individual versions are not specified in the project file. |
| AWS EC2 | t3.medium | Cloud instance type; this is infrastructure, not a software version. |
| Ubuntu | 26.04, as stated in the deployment presentation | The installed server version should be confirmed on the EC2 instance. |
| Apache HTTP Server | Apache2, port 80 | The presentation reports Apache as active. Its exact version and proxy configuration have not been verified. |
| Spring Boot application port | 8080 | Configured in `application.properties`. Ports 8081–8085 are planned test ports and are not configured in the submitted application. |
| Git | Exact version not recorded | Used for source-code management; the server version should be checked. |
| phpMyAdmin / PHP | 5.2.3deb1 / 8.5.4 | Listed in the SQL dump metadata as the database export environment; neither is required to run the Spring Boot application. |



Compile and Run Guide

The project requires Java 17 and MySQL. Maven is included through the Maven Wrapper, so a separate Maven installation is not required.
1. Create the 4701gp_dev database in MySQL. For a new database, run 4701gp_dev.sql.
2. Open PowerShell in the project folder and set the database credentials:
$env:SAS_DB_USERNAME = 'your-mysql-user'
$env:SAS_DB_PASSWORD = 'your-mysql-password'
3. Compile and package the application:
.\mvnw.cmd clean package
4. Start the application:
java -jar target/gp4701-0.0.1-SNAPSHOT.jar --server.port=8080
The application uses port 8080 by default. When the startup completes, open http://localhost:8080/school/admission-requirements in a browser. If the database tables are missing or do not match the entity definitions, the application will not start because Hibernate is configured to validate the schema.