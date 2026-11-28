# ClickKart REST API

Base URL (local): `http://localhost:8080/api` · Interactive docs: `http://localhost:8080/swagger-ui.html`

Auth: `Authorization: Bearer <JWT>` header. Errors are always JSON:
`{ "status": 400, "message": "...", "errors": { "field": "msg" } }` (`errors` only for validation failures).

| Status | Meaning |
|---|---|
| 400 | validation / business rule failed (e.g. not enough stock) |
| 401 | missing / invalid token or bad credentials |
| 403 | logged in but not allowed (e.g. non-admin) |
| 404 | resource not found |
| 409 | conflict (e.g. email already registered, concurrent stock update) |

## Auth
| Method | Path | Body | Response |
|---|---|---|---|
| POST | `/auth/register` | `{name, email, password(min 8)}` | `AuthResponse` (201) |
| POST | `/auth/login` | `{email, password}` | `AuthResponse` |
| GET | `/auth/me` 🔒 | – | `User` |

```
AuthResponse = { token, user: User }
User         = { id, name, email, role: "USER" | "ADMIN" }
```

## Products (public GET, admin write)
| Method | Path | Notes |
|---|---|---|
| GET | `/products` | query: `q, category, brand, minPrice, maxPrice, minRating, inStock(bool), sort, page(0-based), size` → `Page<Product>`. `sort` ∈ `featured` (default), `newest`, `price_asc`, `price_desc`, `rating`, `discount` |
| GET | `/products/{id}` | `Product` |
| GET | `/products/{id}/reviews` | `Review[]` newest first |
| POST | `/products/{id}/reviews` 🔒 | `{rating(1-5), comment}` – one review per user per product (re-posting updates it) → `Review` |
| GET | `/categories` | `[{name, count}]` |
| GET | `/brands` | `string[]` (optional `?category=`) |
| POST | `/products` 🛡 | `ProductRequest` → `Product` (201) |
| PUT | `/products/{id}` 🛡 | `ProductRequest` → `Product` |
| DELETE | `/products/{id}` 🛡 | 204 |

```
Product        = { id, name, description, brand, category, price, mrp, discountPercent,
                   stock, imageUrl, rating, ratingCount }
ProductRequest = { name, description, brand, category, price, mrp?, stock, imageUrl }
Page<T>        = { content: T[], page, size, totalElements, totalPages }
Review         = { id, userName, rating, comment, createdAt }
```

## Cart 🔒 (server side, per user)
| Method | Path | Body |
|---|---|---|
| GET | `/cart` | – → `Cart` |
| POST | `/cart/items` | `{productId, quantity}` (adds to existing qty) → `Cart` |
| PUT | `/cart/items/{productId}` | `{quantity}` (0 removes) → `Cart` |
| DELETE | `/cart/items/{productId}` | → `Cart` |
| DELETE | `/cart` | → `Cart` (empty) |

```
Cart     = { items: CartItem[], totalItems, subtotal, shippingFee, total }
CartItem = { product: Product, quantity, lineTotal }
```
Shipping: free when subtotal >= 499, else 40.

## Wishlist 🔒
| Method | Path | Response |
|---|---|---|
| GET | `/wishlist` | `Product[]` |
| POST | `/wishlist/{productId}` | `Product[]` (idempotent) |
| DELETE | `/wishlist/{productId}` | `Product[]` |

## Orders 🔒
| Method | Path | Notes |
|---|---|---|
| POST | `/orders` | body `{shippingName, phone(10 digits), address, paymentMethod: "COD"|"UPI"|"CARD"}`; creates order from the cart, reduces stock, empties cart → `Order` (201). Payment is **simulated** – no card/UPI data is ever collected. |
| GET | `/orders` | my orders, newest first |
| GET | `/orders/{id}` | my order |
| POST | `/orders/{id}/cancel` | only while status = PLACED; restores stock |

```
Order     = { id, status: "PLACED"|"SHIPPED"|"DELIVERED"|"CANCELLED", subtotal, shippingFee, total,
              shippingName, phone, address, paymentMethod, createdAt, items: OrderItem[] }
OrderItem = { productId, productName, imageUrl, unitPrice, quantity, lineTotal }
```

## Admin 🛡 (role ADMIN)
| Method | Path | Notes |
|---|---|---|
| GET | `/admin/stats` | `{products, users, orders, revenue, lowStock}` |
| GET | `/admin/orders` | all orders (each `Order` also has `customerName`, `customerEmail`) |
| PUT | `/admin/orders/{id}/status` | `{status}` → `Order` |

🔒 = any logged-in user · 🛡 = ADMIN only
