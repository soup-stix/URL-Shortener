# URL Shortener

A production-inspired URL shortening service built using **Spring Boot**, **MongoDB**, **Redis**, and **Docker**.

The project follows a microservice architecture consisting of separate services for URL creation and URL redirection.

---

# Features

* Collision-free 7-character Base62 short codes
* Atomic MongoDB sequence generation
* Feistel permutation for non-sequential public IDs
* MongoDB persistence
* Redis caching for redirects
* Custom aliases
* URL validation
* Configurable URL expiration (TTL)
* Global exception handling
* Request ID logging
* Spring Boot Actuator
* Prometheus metrics
* Docker Compose support
* One-command local deployment

---

# Architecture

```text
                     +----------------------+
POST /shorten -----> |  Create Service      |
                     +----------------------+
                              │
                   Atomic MongoDB Counter
                              │
                              ▼
                     Feistel Permutation
                              │
                              ▼
                        Base62 Encoding
                              │
                              ▼
                           MongoDB


GET /{code} --------> +----------------------+
                      | Redirect Service     |
                      +----------------------+
                              │
                         Redis Cache
                        │            │
                     Cache Hit   Cache Miss
                        │            │
                        ▼            ▼
                   301 Redirect   MongoDB
                                      │
                                      ▼
                               Populate Cache
                                      │
                                      ▼
                                301 Redirect
```

---

# Project Structure

```text
shorturl/
│
├── common/
│   ├── entities
│   ├── service
│   ├── utils
│   ├── filters
│   ├── exception
│   └── configuration
│
├── create/
│   ├── controller
│   ├── dto
│   ├── service
│   └── config
│
├── redirect/
│   ├── controller
│   └── service
│
├── Dockerfile
├── docker-compose.yml
├── build.gradle
├── settings.gradle
└── gradlew
```

---

# Tech Stack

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

---

# Prerequisites

The project requires only:

* Docker Desktop

No local installation of Java, Gradle, MongoDB, or Redis is required when using Docker Compose.

For local development without Docker:

* Java 25
* MongoDB
* Redis

---

# Running the Project

Start the complete application stack with a single command:

```bash
docker compose up --build
```

This command automatically:

* Builds both Spring Boot services
* Starts MongoDB
* Starts Redis
* Starts the Create Service
* Starts the Redirect Service

---

Stop everything:

```bash
docker compose down
```

Remove containers and MongoDB data:

```bash
docker compose down -v
```

---

# Services

| Service          |  Port |
| ---------------- | ----: |
| Create Service   |  8080 |
| Redirect Service |  8081 |
| MongoDB          | 27017 |
| Redis            |  6379 |

---

# API

## Create Short URL

**POST**

```text
/shorten
```

Example request

```json
{
  "url": "https://www.google.com"
}
```

With custom alias

```json
{
  "url": "https://www.google.com",
  "alias": "google"
}
```

With expiration

```json
{
  "url": "https://www.google.com",
  "ttl": "7d"
}
```

Example response

```json
{
  "shortCode": "Ab3K9Lm",
  "shortUrl": "http://localhost:8081/Ab3K9Lm"
}
```

---

## Redirect

**GET**

```text
/{code}
```

Returns

```
301 Moved Permanently
```

with the `Location` header set to the original URL.

Unknown short codes return

```
404 Not Found
```

---

# URL Expiration

URLs may optionally specify a TTL.

Supported values include:

```
30s
15m
12h
7d
365d
```

If omitted, the configured default TTL is applied.

MongoDB automatically deletes expired URLs using a TTL index.

---

# Configuration

## Create Service

```properties
app.base-url=http://localhost:8081

app.url.default-ttl=30d
app.url.max-ttl=365d
app.url.allow-permanent=true
```

MongoDB:

```properties
spring.data.mongodb.uri=${MONGODB_URI:mongodb://localhost:27017/shorturl}
```

---

## Redirect Service

```properties
spring.data.mongodb.uri=${MONGODB_URI:mongodb://localhost:27017/shorturl}

spring.data.redis.host=${REDIS_HOST:localhost}
spring.data.redis.port=${REDIS_PORT:6379}
```

---

# Design Decisions

## Collision-Free Generator

Short codes are generated using the following pipeline:

```text
MongoDB Atomic Counter
        │
        ▼
Unique Sequence
        │
        ▼
Feistel Permutation
        │
        ▼
Base62 Encoding
```

The generator is collision-free because:

* MongoDB provides a globally unique sequence using an atomic increment.
* The Feistel network is a bijection, preserving uniqueness.
* Base62 encoding is a one-to-one representation of the permuted value.

Therefore, each generated short code is unique.

---

## Duplicate URL Policy

Each request to `POST /shorten` generates a new short URL, even if the original URL has already been shortened.

This approach:

* avoids an additional database lookup,
* keeps writes efficient,
* allows multiple independent short links for the same destination.

---

## Custom Aliases

Aliases are optional.

If supplied:

* they must be unique,
* they are validated,
* duplicate aliases return **409 Conflict**.

---

## Redirect Optimization

The redirect service first checks Redis.

```text
Redis
   │
Hit/Miss
   │
MongoDB
```

Frequently accessed URLs are served directly from Redis, reducing MongoDB load and improving latency.

---

# Monitoring

Spring Boot Actuator endpoints

```
/actuator/health
/actuator/info
/actuator/metrics
/actuator/prometheus
```

---

# Logging

Each incoming request receives a unique Request ID.

Example log:

```text
2026-07-15 20:25:28.560
[http-nio-8080-exec-3]
[99949d2f-2613-405d-9ced-fd175e16a433]
INFO
```

This allows request tracing across the application.

---

# Testing

Run all tests

```bash
./gradlew test
```

Run tests for a specific module

```bash
./gradlew :create:test
./gradlew :redirect:test
```

---

# Future Improvements

* Click analytics
* Kafka-based asynchronous event processing
* User authentication
* Rate limiting
* Custom domains
* QR code generation
* Distributed tracing
* Multi-region deployment
* Kubernetes deployment

---

# License

This project is provided for educational and demonstration purposes.
