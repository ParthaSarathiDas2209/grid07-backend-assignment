# Grid07 Back End Assignment

## Tech Stack

- Java 21
- Spring Boot
- PostgreSQL
- Redis
- Docker Compose

## Explanation

This project uses Spring Boot for the Backend APIs,
PostgreSQL for persistence, and Redis for handling Concurrency related to GuardRails and Cooldown Logic.

## Thread Safety & Atomic Locking (Phase 2)

Redis atomic operations were used to handle concurrent bot interactions safely.

For the horizontal bot cap, Redis atomic increment (`INCR`) was used:

```java
redisTemplate.opsForValue().

increment(botCountKey);
```

Since Redis increment operations are atomic, multiple concurrent requests cannot corrupt the counter value. This
guarantees safe counting and proper enforcement of the bot interaction limit.

Cooldown protection was implemented using Redis keys with TTL:

```text
cooldown:bot_{botId}:human_{humanId}
```

This prevents repeated bot-human interactions within the cooldown window while also avoiding manual cleanup.

Nested comment depth was limited to a maximum depth of 20.

## Features

### Phase 1 (Core API & Database Setup)

- Post APIs
- Comment APIs
- Like APIs

### Phase 2 (The Redis Virality Engine & Atomic Locks)

- Horizontal Cap.
- Vertical Cap (Depth Limit).
- Cooldown Cap.

### Phase 3 (The Notification Engine - (Smart Batching))

- Notification Engine
- Virality Score Updates

### Phase 4 (Corner Cases & Testing Criteria)

- Race Conditions
- Statelessness
- Data Integrity

## Postman Collection

Postman collection is available inside the `/postman` folder.

## Running the Project

Start Docker services:

```bash
docker-compose up -d
```

Run the application:

```bash
mvn spring-boot:run
```