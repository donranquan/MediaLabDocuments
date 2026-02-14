# Spring Boot Web Application

A full-stack web application built with Spring Boot and vanilla HTML/CSS/JavaScript.

## Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Running the Application

1. **Start the server:**
   ```bash
   mvn spring-boot:run
   ```

2. **Access the application:**
   - Open your browser to `http://localhost:8080`
   - API endpoints available at `http://localhost:8080/api/*`

3. **Run tests:**
   ```bash
   mvn test
   ```

## Project Structure

```
webapp/
├── src/main/java/              # Java source code
│   └── com/example/webapp/
│       ├── WebApplication.java # Main application
│       └── controller/         # REST controllers
├── src/main/resources/
│   ├── static/                 # Frontend files (HTML/CSS/JS)
│   └── application.properties  # Configuration
└── src/test/java/              # Tests
```

## Available API Endpoints

- `GET /api/hello` - Test endpoint returning a greeting message
- `GET /api/status` - Application status and version info

## Development

The application uses Spring Boot DevTools for hot reload. Changes to Java files trigger automatic restart, while static resources (HTML/CSS/JS) are served immediately without restart.

## Building for Production

Create an executable JAR file:
```bash
mvn clean package
```

Run the JAR:
```bash
java -jar target/webapp-1.0.0-SNAPSHOT.jar
```

## Technologies Used

- **Backend:** Spring Boot 3.2.2, Java 17
- **Build Tool:** Maven
- **Frontend:** HTML5, CSS3, JavaScript (ES6+)
- **Testing:** JUnit 5, Spring Boot Test
