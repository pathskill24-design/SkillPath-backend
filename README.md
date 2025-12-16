# SkillPath Backend API

The backend for SkillPath is a robust Spring Boot application designed to power the AI-driven learning path generator. It handles user authentication, data persistence, and integration with the OpenAI API to deliver personalized educational roadmaps.

## Tech Stack

- **Java 17**: Core language.
- **Spring Boot 3.2.3**: Application framework.
- **Spring Security**: JWT-based authentication and OAuth2 support.
- **PostgreSQL**: Relational database.
- **OpenAI API**: AI engine (optimized with `gpt-5-mini`) for generating learning paths.
- **Maven**: Build and dependency management.
- **Lombok**: Boilerplate reduction.
- **Swagger/OpenAPI**: API documentation.

## Prerequisites

Before running the application, ensure you have the following installed:

- **Java Development Kit (JDK) 17** or higher.
- **Maven** (usually bundled with IDEs, but good to have CLI).
- **PostgreSQL** running locally or accessible remotely.

## Configuration

1.  **Database Setup**:
    - Create a PostgreSQL database named `skillpath`.
    - The application is configured to automatically create/update tables (`ddl-auto: update`).

2.  **Environment Variables**:
    - Create a `.env` file in the `backend` root directory.
    - Populate it with your credentials:

    ```env
    # Database Configuration
    DB_URL=jdbc:postgresql://localhost:5432/skillpath
    DB_USERNAME=your_postgres_user
    DB_PASSWORD=your_postgres_password

    # AI Configuration
    OPENAI_API_KEY=your_openai_api_key_here

    # Security Configuration
    JWT_SECRET=your_very_long_and_secure_random_secret_string_at_least_32_chars
    
    # OAuth2 (Optional - for Google Login)
    GOOGLE_CLIENT_ID=your_google_client_id
    GOOGLE_CLIENT_SECRET=your_google_client_secret

    # CORS Configuration
    FRONTEND_URL=http://localhost:5173
    ```

## Running the Application

1.  **Navigate to the backend directory**:
    ```bash
    cd backend
    ```

2.  **Run with Maven**:
    ```bash
    mvn spring-boot:run
    ```
    
    *Alternatively, you can build the JAR and run it:*
    ```bash
    mvn clean package
    java -jar target/skillpath-0.0.1-SNAPSHOT.jar
    ```

3.  **Verify**:
    - The application will start on `http://localhost:8080`.
    - You should see logs indicating successful connection to the database.

## API Documentation

SkillPath includes interactive API documentation via Swagger UI.

- **URL**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- Use this interface to explore endpoints, test requests, and view data models.

## Project Structure

```
src/main/java/com/skillpath/app
├── ai              # OpenAI service integration
├── config          # Security, CORS, and Swagger config
├── controller      # REST API endpoints
├── dto             # Data Transfer Objects
├── entity          # Database entities
├── repository      # Spring Data JPA repositories
├── service         # Business logic
└── exceptions      # Global exception handling
```

## Troubleshooting

- **Database Connection Refused**: Ensure PostgreSQL is running and the credentials in `.env` are correct. Check that the database `skillpath` exists.
- **OpenAI Errors**: Verify your API key is valid and has credits.
- **CORS Issues**: Ensure `FRONTEND_URL` matches the URL where your frontend is running.

## Docker Deployment

The application includes a multi-stage `Dockerfile` for optimized production builds.

1.  **Build the Image**:
    ```bash
    docker build -t skillpath-backend .
    ```

2.  **Run the Container**:
    ```bash
    docker run -p 8080:8080 \
      -e DB_URL=jdbc:postgresql://host.docker.internal:5432/skillpath \
      -e DB_USERNAME=your_user \
      -e DB_PASSWORD=your_password \
      -e OPENAI_API_KEY=your_key \
      skillpath-backend
    ```

## Security & Permissions

- **Role-Based Access Control (RBAC)**:
    - `USER`: Can generate new learning paths (`POST /ai/recommend`) and view their own history.
    - `ADMIN`: Can view all paths but **cannot** generate new ones via the API.
- **OAuth2 Redirects**:
    - The backend is configured to handle Google OAuth2 callbacks at `{baseUrl}/login/oauth2/code/google`.
    - Ensure your Google Cloud Console "Authorized Redirect URIs" matches this pattern (e.g., `https://your-backend.com/login/oauth2/code/google`).
