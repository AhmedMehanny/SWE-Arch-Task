# SWE-Arch-Task

## Food delivery microservices

The app is split into independently buildable and deployable Spring Boot services:

- **Restaurant Service** owns the menu, prices, and its PostgreSQL database. It listens on port `8081` and supports menu reads and price updates.
- **Orders Service** owns order records and its separate PostgreSQL database; it calls Restaurant Service over HTTP at checkout. It listens on port `8080` inside the compose network.
- **Gateway** gives clients one local entry point and routes traffic to Orders Service. Orders replicas can be scaled independently.

Each team can build and release its service from its own directory. The services share no database or Java code. Docker Compose persists each service's data in a separate named volume.

## Architecture (aligned with Lab 8)

```mermaid
flowchart LR
    Client[Customer / Client] --> Gateway[API Gateway :8080]
    Gateway --> Orders[Orders Service]
    Orders --> PriceCache[Local menu price projection]
    Orders --> OrdersDB[(Orders PostgreSQL)]
    PriceCache -- "refresh every 30s (HTTP)" --> Restaurant[Restaurant Service :8081]
    Restaurant --> MenuDB[(Restaurant PostgreSQL)]
```

The two bounded contexts are **Ordering** (checkout and order records) and **Restaurant Menu** (items and prices). This follows the lab's service-per-domain and database-per-service guidance. Orders keeps a local in-memory price projection and refreshes it from the Restaurant API every 30 seconds (configurable with `MENU_CACHE_REFRESH_MS`). Checkout reads that projection instead of making a network call for every order, which fits the stable menu and lets Orders replicas handle peak traffic independently. A price update can take up to 30 seconds to reach Orders; when the cache is empty, the first checkout refreshes the menu and fails with `503` if Restaurant is unavailable. An event broker is not included because this scenario has no separate post-order work such as billing or notifications. If those are added, an `OrderPlaced` event could decouple those consumers from checkout.

| Lab 8 concern | This project |
| --- | --- |
| Independent deployment | Separate Maven project and Docker image for each service |
| Scale the busy service | Scale Orders Service replicas while Restaurant stays at one replica |
| Isolated data ownership | Separate PostgreSQL service and volume for each domain |
| Inter-service dependency | Orders refreshes a local menu projection over HTTP; checkout reads the projection |
| Failure behavior | Unknown menu item returns `400`; unavailable Restaurant returns `503` when a refresh is needed |

Compose demonstrates replica scaling, but it does not guarantee a 30x throughput increase by itself. That depends on available compute, database capacity, and load testing; the shared Orders database can become the bottleneck.

## Run locally

Requires Docker Desktop with Docker Compose:

```powershell
docker compose up --build
```

The ordering API is available at `http://localhost:8080`; the menu API is available at `http://localhost:8081`.

Place an order (Orders uses its local price projection, refreshed every 30 seconds):

```powershell
curl.exe -X POST http://localhost:8080/orders -H "Content-Type: application/json" -d '{"customer":"Mona","item":"pizza"}'
```

Read the menu and update a price (Restaurant team API):

```powershell
curl.exe http://localhost:8081/menu
curl.exe -X PUT http://localhost:8081/menu/pizza -H "Content-Type: application/json" -d '{"price":135.0}'
```

List orders:

```powershell
curl.exe http://localhost:8080/orders
```

Scale only ordering for peak periods:

```powershell
docker compose up --build --scale orders-service=30
```

The gateway resolves the Orders Service through Docker DNS and forwards requests to available replicas. The Restaurant Service stays at one instance by default.

## Run without Docker

Install JDK 17 and Maven 3.9+, then run each service in a separate terminal:

Start the two databases first (Docker Compose):

```powershell
docker compose up restaurant-db orders-db
```

Then run the apps:

```powershell
cd restaurant-service
mvn spring-boot:run
```

```powershell
cd orders-service
mvn spring-boot:run
```

## API summary

| Method | URL | Owner | Purpose |
| --- | --- | --- | --- |
| `GET` | `/menu` | Restaurant | List item prices |
| `GET` | `/menu/price?item=pizza` | Restaurant | Read a price |
| `PUT` | `/menu/{item}` | Restaurant | Add/update a price with `{"price": 135}` |
| `POST` | `/orders` | Orders | Create an order with `{"customer":"Mona","item":"pizza"}` |
| `GET` | `/orders` | Orders | List persisted orders |
