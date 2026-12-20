<p align="center">
  <img src="docs/goodgather-banner.svg" alt="GoodGather — Good places. Great rewards." width="100%">
</p>

# GoodGather

GoodGather is a multi-merchant loyalty platform built with Java and Spring Boot.
Businesses manage their own reward rules, merchants record purchases and redeem
rewards, and customers join programs and track their points.

## Features

| Role | What they can do |
| --- | --- |
| Admin | Create businesses and merchant accounts, and configure loyalty programs |
| Merchant | Manage the linked business's program, record purchases and redeem rewards |
| Customer | Register, join programs, and view balances and points activity |

- BCrypt password hashing and role-based access with Spring Security
- Merchant actions scoped to the business linked to the signed-in account
- Points earned using the program's rate per complete ₹100 spent
- Balance changes and history entries saved together in a single membership update
- Responsive Thymeleaf pages styled with Bootstrap and a shared stylesheet

## Architecture

```mermaid
flowchart LR
    A[Admin] --> W[Thymeleaf web pages]
    M[Merchant] --> W
    C[Customer] --> W
    W --> S[Spring MVC and Security]
    S --> B[Controllers and points service]
    B --> R[Spring Data MongoDB]
    R --> DB[(MongoDB)]
```

The application stores each customer's membership and points history in MongoDB.
The points service checks the program and membership before changing the balance.

## Tech stack

Java 17 · Spring Boot 4.2 · Spring MVC · Spring Security · Spring Data MongoDB ·
MongoDB · Thymeleaf · Bootstrap 5 · Maven

## Run locally

### Prerequisites

- JDK 17
- A local MongoDB server
- Internet access for the initial Maven dependency download and Bootstrap CDN

### Setup

1. Open this project in IntelliJ or navigate to the folder containing `pom.xml`.
2. Start MongoDB and confirm the connection setting in
   `src/main/resources/application.properties`.

   ```properties
   spring.application.name=goodgather
   spring.mongodb.uri=mongodb://localhost:27017/goodgather
   ```

3. Start the application with the Maven wrapper.

   Windows PowerShell

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   macOS or Linux

   ```bash
   ./mvnw spring-boot:run
   ```

4. Open [http://localhost:8080](http://localhost:8080).

## Local demo walkthrough

1. Register an account at `/register`. For the initial local admin, use MongoDB
   Compass to change that account's `role` in the `goodgather.users` collection
   to `ADMIN`. Sign out and sign back in.
2. As admin, add a business at `/merchants` and create its merchant account at
   `/admin/merchant-accounts`.
3. Sign in as that merchant and configure an active program at `/merchant/program`.
4. Register a separate customer account, open `/customer/programs`, and join
   the business's program.
5. As the merchant, record a purchase at `/merchant/purchases`. Enter the
   customer's email and an amount of at least ₹100 to earn points.
6. Once the customer has enough points, use `/merchant/redemptions` to redeem
   the reward. The customer can review activity at `/customer/dashboard`.

## Project structure

```text
src/main/java/com/goodgather/goodgather/
  user/        Authentication, registration and admin account setup
  merchant/    Business management and merchant actions
  loyalty/     Loyalty program models and management
  membership/  Customer enrollment and membership records
  points/      Points calculations and transaction records
src/main/resources/
  templates/   Thymeleaf pages
  static/css/  Shared visual styles
```

## Scope

GoodGather is a portfolio demonstration. The initial admin role is assigned
manually for local setup. Production use would need additional account
provisioning, email verification, duplicate purchase protection, monitoring,
and a strategy for growing transaction history beyond MongoDB's document limit.

See [portfolio notes](docs/portfolio.md) for a demo script and presentation details.

