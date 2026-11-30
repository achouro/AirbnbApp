<div align="center">

<h1>Airbnb Backend</h1>

<p><strong>Hotel booking & dynamic pricing engine built with Spring Boot, PostgreSQL & Stripe.</strong></p>

![Java 25](https://shields.io)
![Spring Boot](https://shields.io)
![Spring Security](https://shields.io)
![PostgreSQL](https://shields.io)
![Stripe](https://shields.io)
![Docker](https://shields.io)

</div>

<br>

### Architecture

```text
                        ┌──────────────────────┐
                        │     Client / API     │
                        └──────────┬───────────┘
                                   │ HTTP (/api/v1)
                                   ▼
                        ┌──────────────────────┐
                        │   Spring Security    │
                        │ (JWT Access/Refresh) │
                        └──────────┬───────────┘
                                   │
       ┌───────────────────────────┼───────────────────────────┐
       ▼                           ▼                           ▼
┌──────────────┐            ┌──────────────┐            ┌──────────────┐
│ Auth & Users │            │   Hotels &   │            │  Bookings &  │
│  (RBAC/JWT)  │            │  Inventory   │            │   Checkout   │
└──────┬───────┘            └──────┬───────┘            └──────┬───────┘
       │                           │                           │
       │                    ┌──────▼───────┐            ┌──────▼───────┐
       │                    │   Dynamic    │            │    Stripe    │
       │                    │   Pricing    │            │  Checkout &  │
       │                    │ (Decorators) │            │   Webhooks   │
       │                    └──────┬───────┘            └──────┬───────┘
       │                           │                           │
       └───────────────────────────┼───────────────────────────┘
                                   ▼
                        ┌──────────────────────┐
                        │      PostgreSQL      │
                        └──────────────────────┘
```

<br>

### Core Features

* **Auth & RBAC** — Stateless JWT authentication (Access & Refresh tokens) with role-based access (`GUEST`, `HOTEL_MANAGER`)
* **Hotels & Search** — Multi-room property management with city, date-range, and guest-capacity filtering
* **Dynamic Pricing** — Decorator-pattern pricing pipeline chaining 5 real-time rate modifiers
* **Stripe Payments** — End-to-end **Stripe Checkout Sessions** and webhook listeners for automated booking confirmation

<br>

### Dynamic Pricing Engine (Decorator Pattern)

Nightly room rates are calculated dynamically at runtime by wrapping the room's base inventory price through a sequential chain of `PricingStrategy` decorators:

```text
BasePricingStrategy ──▶ SurgePricingStrategy ──▶ OccupancyPricingStrategy ──▶ UrgencyPricingStrategy ──▶ HolidayPricingStrategy
```

| Layer | Decorator | Behavior |
| :--- | :--- | :--- |
| **1. Base** | `BasePricingStrategy` | Initializes the calculation with the room's standard nightly base rate |
| **2. Surge** | `SurgePricingStrategy` | Multiplies the rate by the hotel's configured surge factor during high-demand periods |
| **3. Occupancy** | `OccupancyPricingStrategy` | Increases the nightly rate once booked rooms exceed the occupancy threshold (e.g., >80% capacity) |
| **4. Urgency** | `UrgencyPricingStrategy` | Applies a last-minute premium when the check-in date is within the short-notice booking window |
| **5. Holiday** | `HolidayPricingStrategy` | Adds a seasonal surcharge when the inventory date falls on a holiday or peak travel date |

<br>

### Quick Start

**1. Configure `.env`**
```env
DB_USER=postgres
DB_PASSWORD=your_postgres_password
JWT_SECRET_KEY=your_jwt_secret_key
STRIPE_SECRET_KEY=sk_test_your_stripe_key
STRIPE_WEBHOOK_SECRET=whsec_your_webhook_secret
FRONTEND_URL=http://localhost:8080
```

**2. Run**
```bash
# With Docker
docker compose up --build -d

# Or locally with Maven
./mvnw spring-boot:run
```

Base URL: `http://localhost:8080/api/v1`
