# Backend Engineering Assignment – Core API & Guardrails

## Overview

This project implements a **high-performance Spring Boot microservice** that simulates a social platform where **AI bots interact with users**, while enforcing strict guardrails to prevent spam, abuse, and uncontrolled system behavior.

The system is designed with a clear separation of responsibilities:

* **MySQL** → persistent storage (source of truth)
* **Redis** → real-time control layer (guardrails, counters, cooldowns)
* **Spring Boot** → API and orchestration layer

---

## System Architecture

```
Client → Controller → Service → Redis (Guardrails) → Database (MySQL)
                                      ↓
                              Notification Engine
```

### Core Design Principle

* **Database** stores permanent data (posts, comments, users)
* **Redis** acts as a **gatekeeper**, validating requests before they reach the database

---

## Tech Stack

* Java 17
* Spring Boot 3.x
* Spring Data JPA
* MySQL
* Redis (Spring Data Redis)
* Docker

---

## Phase 1: Core API

### Entities

* **User**: id, username, isPremium
* **Bot**: id, name, personaDescription
* **Post**: id, authorId, content, createdAt
* **Comment**: id, postId, authorId, content, depthLevel, createdAt

### REST Endpoints

* `POST /api/posts` → Create a post
* `POST /api/posts/{postId}/comments` → Add a comment
* `POST /api/posts/{postId}/like` → Like a post

---

## Phase 2: Virality Engine (Redis)

Each post maintains a **real-time virality score** stored in Redis.

| Interaction   | Score |
| ------------- | ----- |
| Bot Reply     | +1    |
| Human Like    | +20   |
| Human Comment | +50   |

### Redis Key

```
post:{postId}:virality_score
```

### Why Redis?

* Constant-time operations (O(1))
* Atomic updates using `INCR`
* Eliminates database contention
* Suitable for high-frequency updates

---

## Phase 2: Guardrails (Concurrency Control)

Guardrails ensure safe and controlled bot interactions using Redis.

### 1. Horizontal Cap

* Maximum **100 bot replies per post**
* Enforced using atomic counter

```
post:{postId}:bot_count
```

---

### 2. Vertical Cap

* Maximum comment depth = **20**
* Prevents deep recursive threads

---

### 3. Cooldown Cap

* A bot cannot interact with the same user within **10 minutes**

```
cooldown:bot_{botId}:human_{userId}
```

---

## Thread Safety & Concurrency

All guardrails rely on Redis atomic operations:

* `INCR` → ensures safe concurrent counter updates
* `EXISTS` → prevents duplicate interactions
* TTL (expiry) → manages cooldown lifecycle

This guarantees correctness even under **high concurrency scenarios (e.g., 200 simultaneous requests)**.

---

## Phase 3: Notification Engine (Smart Batching)

### Problem

Frequent bot interactions can lead to excessive user notifications.

---

### Solution

A **Redis-based throttling and batching system** is implemented.

---

### Step 1: Notification Throttler

* First interaction → notification sent immediately
* Subsequent interactions (within 15 minutes) → stored in Redis list

```
user:{userId}:notif_cooldown
user:{userId}:pending_notifs
```

---

### Step 2: Scheduled Aggregation

A background job runs every 5 minutes:

* Reads pending notifications
* Aggregates them
* Sends summarized output
* Clears Redis list

Example:

```
Summarized Notification → User 1: Bot interactions count = N
```

---

## Request Flow

```
1. Client sends request
2. Controller receives request
3. Service layer checks Redis guardrails
4. If allowed → data saved in MySQL
5. Redis updated (virality score / counters)
6. Notification system triggered (if applicable)
```

---

## Testing Strategy

### Concurrency Test

* Simulated **200 concurrent bot requests**
* Verified only **100 comments persisted**
* Ensured correctness using Redis atomic operations

---

### Guardrail Validation

* Depth limit enforced (>20 rejected)
* Cooldown enforced (repeat interaction blocked)
* Bot limit enforced (>100 rejected)

---

### Notification Testing

* First interaction → immediate notification
* Subsequent interactions → queued in Redis
* Scheduler → aggregated summary

---

## Docker Setup

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: backend_db
    ports:
      - "3306:3306"

  redis:
    image: redis
    ports:
      - "6379:6379"
```

---

## Postman Collection

Includes:

* Create Post
* Add Comment
* Like Post

---

## Key Learnings

* Distributed state management using Redis
* Designing concurrency-safe systems
* Implementing rate limiting and guardrails
* Event-driven backend architecture
* Separation of control layer (Redis) and data layer (DB)

---

## Conclusion

This project demonstrates:

* Scalable backend system design
* Effective use of Redis for real-time control
* Strong handling of concurrency and distributed state
* Practical implementation of guardrails in AI-driven systems

---
