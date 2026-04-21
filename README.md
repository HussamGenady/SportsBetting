# Sports Betting Settlement Service

A Spring Boot application that simulates sports betting event outcome handling
and bet settlement using **Apache Kafka** and **RocketMQ** (mocked).

---

## Architecture

```
POST /api/events/outcome
        │
        ▼
EventOutcomeController
        │
        ▼
EventOutcomeService
        │
        ▼
EventOutcomeProducer  ──► Kafka topic: event-outcomes
                                    │
                                    ▼  (@KafkaListener)
                          EventOutcomeConsumer
                                    │
                                    ▼
                          BetSettlementService
                            ├── query H2 for PENDING bets by eventId
                            ├── resolve WON / LOST per bet
                            ├── persist updated status
                            └── for each bet ►
                                    │
                                    ▼
                          BetSettlementProducer (MOCK)
                            └── logs payload ► RocketMQ topic: bet-settlements
                                    │
                                    ▼
                          BetSettlementConsumer (MOCK)
                            └── logs settlement result
```

---

## Prerequisites

| Tool          | Version  |
|---------------|----------|
| Java          | 17+      |
| Maven         | 3.9+     |
| Docker        | 24+      |
| Docker Compose| v2+      |

---

## Quick Start

### 1 — Start Kafka

```bash
docker-compose up -d
```

Wait about 10 seconds for Kafka to be ready.

### 2 — Build & Run the Application

```bash
mvn clean install -DskipTests
mvn spring-boot:run
```

The application starts on **http://localhost:8080**.

The H2 console is available at **http://localhost:8080/h2-console**
(JDBC URL: `jdbc:h2:mem:bettingdb`, username: `sa`, password: *(empty)*).

On startup, **5 sample PENDING bets** are automatically seeded into the database.

---

## API Reference

### 1. Publish an Event Outcome

```
POST /api/events/outcome
Content-Type: application/json
```

**Request body:**
```json
{
  "eventId":       "EVT-001",
  "eventName":     "Man City vs Arsenal",
  "eventWinnerId": "TEAM-MCI"
}
```

**Response (202 Accepted):**
```json
{
  "status":        "accepted",
  "message":       "Event outcome published to Kafka. Bets will be settled shortly.",
  "eventId":       "EVT-001",
  "eventWinnerId": "TEAM-MCI"
}
```

---

### 2. Place a New Bet

```
POST /api/bets
Content-Type: application/json
```

**Request body:**
```json
{
  "userId":        "user-010",
  "eventId":       "EVT-001",
  "eventMarketId": "MKT-MATCH-WINNER",
  "eventWinnerId": "TEAM-MCI",
  "betAmount":     150.00
}
```

**Response (201 Created):**
```json
{
  "betId":         "3fa85f64-...",
  "userId":        "user-010",
  "eventId":       "EVT-001",
  "eventMarketId": "MKT-MATCH-WINNER",
  "eventWinnerId": "TEAM-MCI",
  "betAmount":     150.00,
  "status":        "PENDING",
  "createdAt":     "2024-05-01T12:00:00",
  "settledAt":     null
}
```

---

### 3. List All Bets

```
GET /api/bets
```

---

### 4. Get Bet by ID

```
GET /api/bets/{betId}
```

---

## End-to-End Demo

Run these commands in order to see the full flow:

```bash
# Step 1 — Check the 5 pre-seeded bets (all PENDING)
curl http://localhost:8080/api/bets | jq .

# Step 2 — Publish an event outcome for EVT-001 (winner: TEAM-MCI)
curl -X POST http://localhost:8080/api/events/outcome \
  -H "Content-Type: application/json" \
  -d '{"eventId":"EVT-001","eventName":"Man City vs Arsenal","eventWinnerId":"TEAM-MCI"}'

# Step 3 — Check bets again — EVT-001 bets should now be WON or LOST
curl http://localhost:8080/api/bets | jq .
```

**Expected outcome for EVT-001:**

| userId   | predictedWinner | result |
|----------|-----------------|--------|
| user-001 | TEAM-MCI        | WON    |
| user-002 | TEAM-ARS        | LOST   |
| user-003 | TEAM-MCI        | WON    |

---

## Running Tests

```bash
mvn test
```

Tests cover:
- Correct WON / LOST assignment per bet
- RocketMQ producer called once per settled bet
- No-op behaviour when no PENDING bets exist
- Settlement message payload correctness

---

## RocketMQ Note

Per the assignment conditions, RocketMQ is **mocked**. The producer and consumer
classes exist as proper Spring beans (`BetSettlementProducer`, `BetSettlementConsumer`)
and simulate the full produce → consume cycle via direct method calls, logging all
payloads with `[ROCKETMQ-PRODUCER]` and `[ROCKETMQ-CONSUMER]` prefixes.

To integrate a real RocketMQ broker, replace `BetSettlementProducer.send()` with
`DefaultMQProducer.send()` and annotate `BetSettlementConsumer` with
`@RocketMQMessageListener`.

---

## Project Structure

```
src/main/java/com/sporty/betting/
├── BettingApplication.java
├── config/
│   ├── KafkaConfig.java
│   └── DataSeeder.java
├── controller/
│   ├── EventOutcomeController.java
│   ├── BetController.java
│   └── GlobalExceptionHandler.java
├── dto/
│   ├── EventOutcomeRequest.java
│   ├── EventOutcomeMessage.java
│   ├── BetSettlementMessage.java
│   ├── BetRequest.java
│   └── BetResponse.java
├── entity/
│   └── Bet.java
├── enums/
│   └── BetStatus.java
├── repository/
│   └── BetRepository.java
├── service/
│   ├── EventOutcomeService.java
│   ├── BetSettlementService.java
│   └── BetService.java
├── kafka/
│   ├── EventOutcomeProducer.java
│   └── EventOutcomeConsumer.java
└── rocketmq/
    ├── BetSettlementProducer.java
    └── BetSettlementConsumer.java
```
