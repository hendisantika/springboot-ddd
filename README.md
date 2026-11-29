# springboot-ddd

[![Java CI with Maven](https://github.com/hendisantika/springboot-ddd/actions/workflows/maven.yml/badge.svg)](https://github.com/hendisantika/springboot-ddd/actions/workflows/maven.yml)
![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2026.0.0-6DB33F?logo=spring)
![Dependabot](https://img.shields.io/badge/Dependabot-enabled-025E8C?logo=dependabot)

Contoh penerapan **Domain-Driven Design (DDD)** dengan Spring Boot. Sebuah proses pengajuan kredit (KPR) dipecah
menjadi beberapa *bounded context* yang berkomunikasi lewat *domain event* melalui RabbitMQ (Spring Cloud Stream).

## Arsitektur

```
┌──────────────────┐   CreditApplicationSubmittedTopic   ┌──────────────────┐
│   credit-sales   │ ──────────────────────────────────▶ │  credit-agency   │
│  (port 8080)     │          (RabbitMQ / JSON)          │   (port 8081)    │
│  Thymeleaf UI    │                                     │  rating + Atom   │
└──────────────────┘                                     └────────┬─────────┘
                                                                  │ Atom feed
                                                                  ▼
                                                         ┌──────────────────┐
                                                         │     scoring      │
                                                         │ (hexagonal: in/  │
                                                         │  out adapters,   │
                                                         │  aggregates)     │
                                                         └──────────────────┘
```

| Modul                    | Bounded context | Deskripsi                                                                                  |
|--------------------------|-----------------|--------------------------------------------------------------------------------------------|
| `credit-sales`           | Credit Sales    | UI pengajuan kredit (applicant, household, financing, real estate) & publish event         |
| `credit-agency`          | Credit Agency   | Konsumsi event `ApplicationSubmitted`, menghitung *person rating*, expose REST & Atom feed |
| `scoring/aggregates`     | Scoring         | Aggregate untuk scoring                                                                    |
| `scoring/sharedmodel`    | Scoring         | *Value object* bersama (`Money`, `PersonId`, `ApplicationNumber`)                          |
| `scoring/adafter-input`  | Scoring         | Input adapter (work in progress, belum ikut CI)                                            |
| `scoring/adapters-output`| Scoring         | Output adapter (work in progress, belum ikut CI)                                           |

## Tech Stack

- **Java 25** (Temurin)
- **Spring Boot 4.2.0** — Web MVC, Data JPA, HATEOAS, Thymeleaf, Actuator, Validation (Jakarta EE)
- **Spring Cloud 2026.0.0** — Spring Cloud Stream (functional model) + RabbitMQ binder
- **H2** in-memory database
- **ROME** untuk Atom feed
- **JUnit 5** untuk testing
- **Maven 3.9** (Maven Wrapper disertakan di tiap modul)

## Prasyarat

- JDK 25
- Maven 3.9+ (atau gunakan `./mvnw`)
- RabbitMQ (untuk komunikasi antar service), mis. via Docker:

```bash
docker run -d --name rabbit-mq -p 5672:5672 -p 15672:15672 rabbitmq:4-management
```

## Build & Test

Setiap modul adalah project Maven mandiri:

```bash
cd credit-agency       && ./mvnw verify && cd ..
cd credit-sales        && ./mvnw verify && cd ..
cd scoring/aggregates  && ./mvnw verify && cd ../..
cd scoring/sharedmodel && ./mvnw verify && cd ../..
```

## Menjalankan Aplikasi

```bash
# Terminal 1
cd credit-sales && ./mvnw spring-boot:run

# Terminal 2
cd credit-agency && ./mvnw spring-boot:run
```

| Service       | URL                                         | Keterangan                        |
|---------------|---------------------------------------------|-----------------------------------|
| credit-sales  | http://localhost:8080                       | UI pengajuan kredit               |
| credit-agency | http://localhost:8081/person-rating/feed    | Atom feed person rating           |
| credit-agency | http://localhost:8081/rating/rest/{id}      | Detail rating (REST/HATEOAS)      |
| keduanya      | http://localhost:{port}/actuator/health     | Health check                      |

## Screenshots

Diambil dari aplikasi yang berjalan di JDK 25 + RabbitMQ 4.4.

**credit-sales — halaman utama** (`http://localhost:8080`)

![credit-sales home](img/credit-sales-home.png)

> Gambar banner `BigPugLoans.jpg` yang dirujuk `index.html` tidak ada di repo, jadi tampil sebagai gambar rusak.

**credit-agency — Atom feed person rating** (`http://localhost:8081/person-rating/feed`)

![credit-agency atom feed](img/credit-agency-feed.png)

**credit-agency — health check** (`http://localhost:8081/actuator/health`)

![credit-agency health](img/credit-agency-health.png)

**RabbitMQ — exchange `CreditApplicationSubmittedTopic`** dibuat otomatis oleh Spring Cloud Stream

![rabbitmq exchanges](img/rabbitmq-exchanges.png)

### Messaging (Spring Cloud Stream)

- `credit-sales` menyediakan output binding `creditApplicationSubmittedOut`
  (konstanta `CreditSalesFunnelChannels.CREDIT_APPLICATION_SUBMITTED_OUT`) untuk dipakai dengan `StreamBridge#send`.
- `credit-agency` menerima event lewat bean fungsional `Consumer<ApplicationSubmittedEvent> applicationSubmittedIn`
  (binding `applicationSubmittedIn-in-0`).
- Keduanya terhubung ke destination `CreditApplicationSubmittedTopic`.

## Docker

```bash
cd credit-agency && ./mvnw package -DskipTests && docker build -t credit-agency .
cd ../credit-sales && ./mvnw package -DskipTests && docker build -t credit-sales .
```

Image berbasis `eclipse-temurin:25-jre-alpine`.

## CI/CD & Dependency Management

- **GitHub Actions** (`.github/workflows/maven.yml`): build & test setiap modul secara paralel (matrix) di JDK 25,
  lalu submit dependency graph ke GitHub pada push ke `master`.
- **Dependabot** (`.github/dependabot.yml`): update mingguan (Senin 05:00 WIB) untuk Maven (tiap modul), Docker
  image, dan GitHub Actions — dengan *grouping* (Spring Boot, Spring Cloud, Spring Framework, test, Maven plugins,
  minor/patch) dan label otomatis.

## Author

**Hendi Santika** — [s.id/hendisantika](https://s.id/hendisantika) · Telegram [@hendisantika34](https://t.me/hendisantika34)
