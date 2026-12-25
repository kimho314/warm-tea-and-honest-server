# Warm Tea and Honest Reviews Server

A Spring Boot-based backend application for managing book reviews. This project provides an
administrative system for creating and managing book reviews with cover images, integrated with
Oracle Database via Spring Data JDBC for persistence and Spring Security for authentication.

## Features

- **Admin Authentication**: Secure login using Spring Security with HTTP Basic authentication and
  custom entry points.
- **Review Management**: Create, retrieve, update, and delete book reviews including title, author,
  rating,
  categories, and content.
- **Image Storage**: Support for uploading book cover images to **AWS S3** and retrieving their
  public URLs.
- **Category Management**: Dynamic category handling and storage with automatic registration of new
  categories.
- **API Documentation**: Integrated with Spring REST Docs for automated API documentation
  generation.
- **Logging**: Comprehensive logging of controller activities using AspectJ.

## Tech Stack

- **Java**: 25
- **Framework**: Spring Boot 4.0.2
- **Database**: Oracle Database, Spring Data JDBC and Oracle UCP
- **Cloud Storage**: AWS S3 (via Spring Cloud AWS)
- **Security**: Spring Security (HTTP Basic)
- **Build Tool**: Gradle
- **Testing**: JUnit 5, MockMvc, Spring REST Docs

## Project Structure

- `src/main/java/com/luna/warmteaandhonestreviews/`
    - `controller/`: REST endpoints for public and administrative access.
    - `service/`: Business logic for reviews, S3 storage, and user management.
    - `repository/`: Spring Data JDBC repositories including custom implementations.
    - `domain/`: Entity models (User, BookReview, Category).
    - `dto/`: Data Transfer Objects for API requests and responses.
    - `config/`: Configuration for JDBC, security, and global exception handling.
    - `auth/`: Security-related components like UserDetailsService and Role enums.
    - `advisor/`: AOP-based logging for controllers.
    - `core/`: Utility classes.
    - `exception/`: Custom exception classes.

## Getting Started

### Prerequisites

- Java 25 JDK
- Oracle Database and access to the configured OCI Vault secret
- AWS S3 bucket and credentials
- Docker (optional, for containerized deployment)

### Configuration

The application is configured via `src/main/resources/application.yml` and profile-specific files
like `application-dev.yml` or `application-prod.yml`.

Key configuration items:

- **Database**: The default `dev` and `prod` profiles configure `spring.datasource.url` using an
  OCI Vault JDBC configuration provider and Oracle UCP. The runtime needs OCI access to the
  corresponding vault secret and database. Override the datasource configuration for another setup.
- **Schema**: Both profiles enable SQL initialization from `src/main/resources/schema.sql`.
- **AWS**: Configure `spring.cloud.aws.credentials.access-key`,
  `spring.cloud.aws.credentials.secret-key`,
  `spring.cloud.aws.region.static`, `s3.bucket`, and `s3.file-path`. Use external configuration for
  credentials rather than committing secrets.
- **Upload Directory**: `app.upload.dir` defaults to `public/covers`; review covers are uploaded to
  S3.

### Build and Run

To build the project and run tests:

```bash
./gradlew build
```

To run the application locally:

```bash
./gradlew bootRun
```

### Docker Support

The project includes a `Dockerfile` for containerization and is configured for CI/CD via GitHub
Actions.

To build and run using Docker:

```bash
docker build -t warm-tea-and-honest-api .
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL="your_oracle_jdbc_url" \
  -e SPRING_CLOUD_AWS_CREDENTIALS_ACCESS_KEY="your_access_key" \
  -e SPRING_CLOUD_AWS_CREDENTIALS_SECRET_KEY="your_secret_key" \
  warm-tea-and-honest-api
```

The image activates the `prod` profile and listens on port `8080`. Supply any additional Oracle
credentials, wallet, and OCI configuration required by your datasource.

If Maven Central returns HTTP 429 during an image build, the Docker build retries Gradle twice
after short delays. CI also caches Docker build layers to reduce repeated downloads. If rate limits
persist, wait and retry; networks with shared outbound IPs may need an approved Maven proxy.

### CI/CD

A GitHub Actions pipeline (`.github/workflows/deploy.yml`) is set up to:

1. Build and test on every push/PR to `main`.
2. Build and push a Docker image to Docker Hub on push to `main`.
3. Deploy the latest image to an Oracle Server via SSH.

### Default Admin User

On startup, if the username `NilKim` does not exist, `CustomCommandLineRunner` deletes all users
and creates this default admin:

- **Username**: `NilKim`

This hard-coded account and deletion behavior are unsafe for production; review them before
deployment.

## API Endpoints

### Admin API

- `POST /admin/login`: Login with a JSON body containing `username` and `password` (public).
- Other `/admin/reviews` endpoints require HTTP Basic authentication with the admin role.
- `GET /admin/reviews`: Get a paginated list of reviews (`page`, `offset`).
- `GET /admin/reviews/{id}`: Get details of a specific review.
- `POST /admin/reviews`: Create a new review (`multipart/form-data`).
    - Parts: `cover` (file), `title`, `author`, `rating`, `page`, `language`, `category` (JSON
      array), `content`, `publishedAt` (yyyy-MM-dd), `excerpt` (optional).
- `DELETE /admin/reviews/{id}`: Delete a specific review.
- `PUT /admin/reviews/{id}`: Update a review using optional multipart parts matching creation.
- `GET /admin/reviews/{id}/image`: Get the S3 image URL for a specific review.

### Public API

- `GET /api/reviews`: Get reviews.
    - Paginated (both parameters required): `?page=0&offset=6&category=science`
    - Recent: `?sort=latest` (the value is currently ignored; returns the six newest by creation
      time)
- `GET /api/reviews/{id}`: Get details of a specific review.
- `GET /api/reviews/{id}/image`: Get the S3 image URL for a specific review.
- `GET /api/categories`: Get all available categories.

## Documentation

- **Database Schema**: The Oracle schema is described in [schema.md](schema.md).
- **API Documentation**: Can be generated using Asciidoctor:

```bash
./gradlew asciidoctor
```

The generated documentation will be available in `build/docs/asciidoc`.

## License

This project is for private use or according to the terms specified by the project owner.
