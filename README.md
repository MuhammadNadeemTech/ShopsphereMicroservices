# ShopSphere (Spring Boot Microservices + Eureka + API Gateway)

ShopSphere is a mini e-commerce backend to learn how **microservices**, **service discovery (Eureka)** and an **API Gateway** work together.

Tech: Java 17, Spring Boot 3.3.4, Spring Cloud 2023.0.3, Maven.

Architecture style: **microservices**, and inside each business service the code follows the **MVC pattern** (Model - View - Controller) with extra Service and Repository layers.

## Architecture

```
                 Client (browser / Postman / curl)
                              |
                              v
                  +-----------------------+
                  |  API Gateway  :8080   |
                  +-----------------------+
                     |                |
          /products/** |                | /orders/**
                     v                v
          +----------------+   +----------------+
          | product-service|<--| order-service  |
          |     :8081      |   |     :8082      |
          +----------------+   +----------------+
                     \                /
                      \  register    /
                       v            v
                  +-----------------------+
                  | Eureka Server  :8761  |
                  +-----------------------+
```

## Services

| Service | Port | Job |
|---|---|---|
| `discovery-server` | 8761 | Eureka server. The "phone book": keeps the list of running services. |
| `api-gateway` | 8080 | Single entry point. Routes requests to the right service. |
| `product-service` | 8081 | Lists products and adds new ones (in-memory data). |
| `order-service` | 8082 | Creates orders. Calls `product-service` to get the price. |

## Key ideas (simple version)

- **Microservice**: a small app that does one job and runs on its own.
- **Eureka (service discovery)**: services tell Eureka "I am here". Others ask Eureka "where is service X?". So nobody hard-codes `localhost:8081`.
- **API Gateway**: clients talk to one address only. The gateway forwards the call. Route example: `lb://product-service` means "find product-service in Eureka and send it there".
- **Service-to-service call**: `order-service` calls `http://product-service/products/1`. The `@LoadBalanced` RestTemplate replaces the name with a real address from Eureka.

## API endpoints (all through the gateway on port 8080)

| Method | URL | What it does |
|---|---|---|
| GET | `/products` | List all products |
| GET | `/products/{id}` | Get one product |
| POST | `/products` | Add a new product (`{"name": "...", "price": 0}`) |
| POST | `/orders` | Create an order (`{"productId": 1, "quantity": 2}`) |
| GET | `/orders` | List all orders |

Data is stored in memory, so it resets when a service restarts.

## MVC architecture inside the services

`product-service` and `order-service` are built with MVC. Each request flows like this:

```
Client -> Controller -> Service -> Repository -> Model (data)
                                        |
Client <---- JSON response (the "View") <-
```

| Layer | Package | Job |
|---|---|---|
| **Model** | `model` | The data classes (`Product`, `Order`). |
| **View** | (JSON) | This is a REST API, so the "view" is the JSON the client receives. There are no HTML pages. |
| **Controller** | `controller` | Receives the HTTP request, calls the service, returns the response. No logic. |
| **Service** | `service` | Business logic (e.g. calculate the total price, call product-service). |
| **Repository** | `repository` | Reads and saves data (in-memory here; can be replaced by a database). |
| Extra: **DTO** | `dto` | Small classes for data moving in and out of the API. |
| Extra: **Exception** | `exception` | Custom errors (e.g. product not found -> HTTP 404). |
| Extra: **Config** | `config` | Bean setup (the load-balanced `RestTemplate`). |

`discovery-server` and `api-gateway` have no business logic, so they do not need MVC layers.

Why this is good: each layer has one job, so the code is easy to read, test and change.

## How to run

You need **JDK 17+** and **Maven** (or open each folder in IntelliJ / VS Code and run the main class).

Start in this order, each in its own terminal:

```bash
cd discovery-server && mvn spring-boot:run     # 1. Eureka first
cd product-service  && mvn spring-boot:run     # 2.
cd order-service    && mvn spring-boot:run     # 3.
cd api-gateway      && mvn spring-boot:run     # 4. Gateway last
```

Open the Eureka dashboard: http://localhost:8761
After a few seconds you should see `PRODUCT-SERVICE`, `ORDER-SERVICE` and `API-GATEWAY` registered.

## Try it (always through the gateway, port 8080)

```bash
# list products
curl http://localhost:8080/products

# one product
curl http://localhost:8080/products/1

# add a new product
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Keyboard", "price": 75.5}'

# create an order (order-service calls product-service behind the scenes)
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 1, "quantity": 2}'

# list orders
curl http://localhost:8080/orders

# product that does not exist -> 404
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 99, "quantity": 1}'
```

Expected result of the order call:

```json
{"id":1,"productName":"Laptop","quantity":2,"totalPrice":2400.0}
```

## Troubleshooting: Maven "403 Forbidden"

Some networks block `repo.maven.apache.org`. Each `pom.xml` already lists two mirrors (Google, Aliyun) before the original, so Maven should switch automatically. If it still fails:

1. In IntelliJ: Maven window -> **Reload All Maven Projects** (or run `mvn clean package -U`).
2. Copy `settings-mirror.xml` to `C:\Users\<you>\.m2\settings.xml`.
3. Try a VPN or a different network (for example, a phone hotspot).

## Experiments to learn more

1. Stop `product-service` and watch it disappear from the Eureka dashboard (takes up to ~90 seconds).
2. Run a second `product-service` on another port: `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8083`. Call `/products` many times. The gateway load-balances between both.
3. Add a new route in `api-gateway/src/main/resources/application.yml`.

## Project structure

```
shopsphere-microservices/
├── discovery-server/            (Eureka)
├── api-gateway/                 (Spring Cloud Gateway)
├── product-service/
│   └── src/main/java/com/example/productservice/
│       ├── controller/   ProductController
│       ├── service/      ProductService
│       ├── repository/   ProductRepository
│       ├── model/        Product
│       ├── dto/          ProductRequest
│       └── exception/    ProductNotFoundException, InvalidProductException
├── order-service/
│   └── src/main/java/com/example/orderservice/
│       ├── controller/   OrderController
│       ├── service/      OrderService
│       ├── repository/   OrderRepository
│       ├── model/        Order
│       ├── dto/          OrderRequest, ProductResponse
│       ├── config/       AppConfig
│       └── exception/    ProductNotFoundException
├── settings-mirror.xml          (optional, see Troubleshooting)
├── README.md
├── LICENSE
└── .gitignore
```

## Ideas for next steps

- Add a real database (H2 / PostgreSQL) to each service
- Replace `RestTemplate` with OpenFeign
- Add Resilience4j (circuit breaker, retry)
- Add JWT security at the gateway
- Add Docker Compose

## License

MIT
