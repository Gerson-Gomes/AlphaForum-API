# Alpha Forum API

A RESTful CRUD API for a web forum, built with Spring Boot, PostgreSQL, and JWT Authentication.

## Prerequisites

- **Java 21**
- **Maven**
- **PostgreSQL** running locally or via Docker.

## Configuration

The application is configured out of the box to connect to a PostgreSQL database with the following default credentials (which can be overridden via environment variables):

- **DB_HOST**: localhost
- **DB_PORT**: 5432
- **DB_NAME**: alphaforum
- **DB_USERNAME**: alphaforum
- **DB_PASSWORD**: alphaforum
- **SERVER_PORT**: 8080
- **JWT_SECRET**: Use at least a 32-byte secret key.
- **JWT_EXPIRATION_MS**: 86400000 (1 day)

## How to Run

1. Ensure your PostgreSQL database is running and matches the credentials in `application.yml` or your environment variables.
2. Compile and run the application using Maven:
   ```bash
   ./mvnw spring-boot:run
   ```
3. The server will start on `http://localhost:8080`.

## API Endpoints

The API is versioned at `v1`. Base URL: `http://localhost:8080/api/v1`

### Authentication (`/auth`)
- `POST /auth/register` - Register a new user and returns a JWT token.
- `POST /auth/login` - Authenticate a user and returns a JWT token.

### Users (`/users`)
- `GET /users/me` - Get current authenticated user profile (requires auth).
- `PUT /users/me` - Update current user profile (requires auth).
- `GET /users/{username}` - Get a user's public profile (no email).

### Categories (`/categories`)
- `GET /categories` - List all categories.
- `GET /categories/{slug}` - Get a single category by its slug.
- `POST /categories` - Create a new category *(Admin only)*.
- `PUT /categories/{id}` - Update a category *(Admin only)*.
- `DELETE /categories/{id}` - Delete a category if it has no threads *(Admin only)*.

### Threads (`/threads`)
- `GET /threads/category/{categorySlug}` - List paginated threads in a category.
- `GET /threads/{slug}` - Get a single thread by its slug.
- `POST /threads` - Create a new discussion thread (requires auth).
- `PUT /threads/{id}` - Update a thread *(Thread author only)*.
- `DELETE /threads/{id}` - Delete a thread and its posts *(Author, Moderator, or Admin)*.
- `PATCH /threads/{id}/pin` - Pin or unpin a thread *(Moderator or Admin)*.
- `PATCH /threads/{id}/lock` - Lock or unlock a thread *(Moderator or Admin)*.

### Posts (`/posts`)
- `GET /posts/thread/{threadId}` - List paginated posts in a thread.
- `GET /posts/{id}` - Get a single post by ID.
- `POST /posts` - Create a new post or reply in a thread (requires auth).
- `PUT /posts/{id}` - Update a post *(Post author only)*.
- `DELETE /posts/{id}` - Delete a post *(Author, Moderator, or Admin)*.

## API Documentation

This project uses SpringDoc OpenAPI. When the application is running, you can access the Swagger UI documentation at:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html` (or `http://localhost:8080/swagger-ui/index.html`)
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`
