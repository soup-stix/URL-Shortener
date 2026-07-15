# URL Shortener

A microservice-based URL shortener built with Spring Boot, MongoDB, and Redis.

## Overview

This project consists of two independently deployable services:

* **Create Service** – Generates short URLs.
* **Redirect Service** – Resolves short URLs and redirects users to the original URL.

The services share a common module containing entities, utilities, MongoDB access, exception handling, and common configuration.

## Architecture

```text
                    +----------------------+
POST /shorten ----> |  Create Service      |
                    +----------------------+
                             │
                     Atomic Mongo Counter
                             │
                             ▼
                     Feistel Permutation
                             │
                             ▼
                        Base62 Encoding
                             │
                             ▼
                          MongoDB


GET /{code} -------> +----------------------+
                     | Redirect Service     |
                     +----------------------+
                          │
                    Redis Cache
                     │       │
                  HIT│       │MISS
                     ▼       ▼
                 Redirect  MongoDB
```

## Features

* Generate collision-free 7-character Base62 short codes.
* Redirect using HTTP **301 Moved Permanently**.
* MongoDB persistence.
* Redis caching for fast redirects.
* Custom aliases.
* URL validation.
* Configurable expiration (TTL).
* Global exception handling.
* Request ID logging.
* Spring Boot Actuator.
* Prometheus metrics endpoint.

## Tech Stack

* Java 25
* Spring Boot 4
* Spring Data MongoDB
* Spring Data Redis
* MongoDB
* Redis
* Gradle
* Lombok
* Spring Boot Actuator
* Prometheus

## Project Structure

```text
shorturl/
│
├── common/
│   ├── entities
│   ├── service
│   ├── utils
│   ├── filters
│   ├── exceptions
│   └── configuration
│
├── create/
│   ├── controller
│   ├── service
│   └── dto
│
├── redirect/
│   ├── controller
│   └── service
│
├── build.gradle
└── settings.gradle
```

## Prerequisites

Install:

* Java 25
* Gradle (or use the included Gradle Wrapper)
* MongoDB
* Redis

Verify Java:

```bash
java -version
```

Verify Gradle:

```bash
gradlew --version
```

## Configuration

### MongoDB

Default:

```properties
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27017
spring.data.mongodb.database=shorturl
```

### Redis

```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

### URL Shortener

```properties
app.url.base-url=http://localhost:8081
app.url.default-ttl=30d
app.url.max-ttl=365d
app.url.allow-permanent=true
```

## Building

From the project root:

```bash
gradlew clean build
```

## Running the Services

### Create Service

```bash
gradlew :create:bootRun
```

Runs on:

```
http://localhost:8080
```

### Redirect Service

```bash
gradlew :redirect:bootRun
```

Runs on:

```
http://localhost:8081
```

Both services can also be started together using an IntelliJ Compound Run Configuration.

## API

### Create Short URL

**POST**

```
/shorten
```

Example request:

```json
{
  "url": "https://www.google.com"
}
```

or

```json
{
  "url": "https://www.google.com",
  "alias": "google"
}
```

Example response:

```json
{
  "shortCode": "Ab3K9Lm",
  "shortUrl": "http://localhost:8081/Ab3K9Lm"
}
```

### Redirect

**GET**

```
/{code}
```

Returns:

```
301 Moved Permanently
```

with the `Location` header pointing to the original URL.

Unknown codes return:

```
404 Not Found
```

## Design Decisions

### Collision-Free Short Code Generation

The system generates short codes using the following pipeline:

```
Mongo Atomic Counter
        ↓
Unique Sequence Number
        ↓
Feistel Permutation
        ↓
Base62 Encoding
```

This approach guarantees uniqueness because:

* MongoDB's atomic counter produces a unique sequence.
* A Feistel network is a bijection, preserving uniqueness.
* Base62 encoding is reversible and one-to-one.

Therefore, no two generated short codes collide.

### Duplicate URL Policy

Each request to `POST /shorten` generates a **new** short URL, even if the original URL has been shortened previously.

This avoids an additional database lookup before insertion and allows multiple independent short links for the same destination.

### Custom Aliases

Clients may optionally provide a custom alias.

* Alias must be unique.
* Existing aliases return **409 Conflict**.

### Redirect Performance

Redirect requests first check Redis.

```
Redis HIT
    ↓
Immediate Redirect

Redis MISS
    ↓
MongoDB Lookup
    ↓
Populate Redis
    ↓
Redirect
```

This minimizes MongoDB reads for frequently accessed URLs.

## Monitoring

Actuator endpoints:

```
/actuator/health
/actuator/prometheus
```

## Testing

Run all tests:

```bash
gradlew test
```

Run tests for a specific module:

```bash
gradlew :create:test
gradlew :redirect:test
```

## Future Improvements

* Click analytics
* User authentication
* Rate limiting
* Distributed tracing
* Kafka-based analytics pipeline
* Custom domains
* QR code generation
* Bulk URL shortening

## License

This project is intended for educational and demonstration purposes.
