# Microservice Test Project

Spring Cloud mini project with Eureka discovery, an API gateway, and domain services.

## Services

| Service | Port | Path prefix |
|---|---|---|
| discoveryserver | 8761 | Eureka UI |
| apigateway | 8080 | `/` |
| userservice | 8081 | `/api/auth/**`, `/api/users/**` |
| inventoryservice | 8082 | `/api/inventory/**` |
| orderservice | 8083 | `/api/orders/**` |

## User API

- `POST /api/auth/register` — register user
- `POST /api/auth/login` — login and obtain JWT
- `GET /api/auth/validate` — validate token (authenticated)
- `GET /api/users/me` — get current user profile (authenticated)
- `PUT /api/users/{id}/role` — update user role (`ADMIN`)

## Inventory API

- `POST /api/inventory` — create item
- `GET /api/inventory` — list items
- `GET /api/inventory/{id}` — get by id
- `GET /api/inventory/sku/{sku}` — get by SKU
- `PUT /api/inventory/{id}` — update item
- `POST /api/inventory/sku/{sku}/adjust` — adjust stock (`quantityDelta`)
- `GET /api/inventory/sku/{sku}/availability?quantity=1` — check stock
- `DELETE /api/inventory/{id}` — delete item

## Order API

- `POST /api/orders` — create order
- `GET /api/orders` — list orders
- `GET /api/orders/{id}` — get by id
- `GET /api/orders/user/{userId}` — list by user
- `PUT /api/orders/{id}/status` — update status
- `POST /api/orders/{id}/cancel` — cancel order
- `DELETE /api/orders/{id}` — delete order

