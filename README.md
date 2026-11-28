# 🛒 ClickKart

A full-stack e-commerce web app inspired by Amazon / Flipkart: browse and search a catalogue, manage a cart and wishlist, check out, track orders, and run the store from an admin dashboard.

**Stack:** Java 17 · Spring Boot 3.5 · Spring Security (JWT) · Spring Data JPA · H2 / MySQL · React 19 · Vite · React Router · Docker

## Features

**Shopping**
- Product catalogue with search, category / brand filters, price range, sorting (price, discount, rating, newest) and URL-driven pagination
- Product pages with discount (MRP vs price), stock status and customer reviews & ratings (one review per user, editable)
- Cart that works for guests and is **merged into the server cart on login**
- Wishlist
- Checkout (COD / UPI / Card) with free-shipping threshold (₹499) — *payment is simulated; no payment data is collected or stored*
- Order history, order details and cancellation (stock is restored automatically)

**Admin**
- Dashboard with store stats
- Product CRUD
- Order management and status updates (Placed → Shipped → Delivered / Cancelled)

**Engineering**
- Stateless JWT authentication, BCrypt password hashing, role-based access (`USER` / `ADMIN`)
- Prices and totals are **always computed on the server**, never trusted from the client
- Orders are transactional (stock check → stock reduction → price snapshot → cart cleared) with optimistic locking on products
- Ownership checks: a user can't read another user's orders (returns 404)
- Consistent JSON error format, bean validation, CORS allow-list from config
- OpenAPI / Swagger UI, health endpoint
- Light / dark theme, lazy-loaded routes, error boundary
- Integration + unit tests, GitHub Actions CI, Docker + docker-compose

## Quick start (no database needed)

The default profile uses an in-memory H2 database and seeds demo products, so you can run it right away.

```bash
# 1) Backend  (http://localhost:8080)
cd backend
./mvnw spring-boot:run

# 2) Frontend (http://localhost:5173)
cd frontend
cp .env.example .env
npm install
npm run dev
```

Demo admin (in-memory demo only — it disappears when you stop the app): `admin@clickkart.dev` / `Admin@123`
Register any new account from the UI to try the customer flow.

API docs: http://localhost:8080/swagger-ui.html · REST reference: [`docs/API.md`](docs/API.md)

## Run everything with Docker (MySQL)

```bash
cp .env.example .env        # then edit the values - .env is git-ignored
docker compose up --build
```

Frontend → http://localhost:3000 · API → http://localhost:8080

## Configuration

All sensitive values come from environment variables — nothing secret is stored in the repo.

| Variable | Purpose | Default |
|---|---|---|
| `JWT_SECRET` | Token signing key (32+ chars). **Required in production.** | random key per start (dev only) |
| `SPRING_PROFILES_ACTIVE` | `mysql` to use MySQL instead of H2 | H2 |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | MySQL connection | localhost / root / – |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Admin account created at startup (only if a password is set) | demo values on H2 only |
| `CORS_ORIGINS` | Comma-separated allowed frontend origins | `http://localhost:5173,http://localhost:3000` |
| `SEED_DATA` | Seed demo products | `true` |
| `VITE_API_URL` (frontend) | Backend base URL | `http://localhost:8080/api` |

## Tests

```bash
cd backend && ./mvnw verify          # unit + API integration tests
cd frontend && npm run lint && npm run build
```

## Project structure

```
backend/   Spring Boot API  (controller → service → repository → entity, dto, config, exception)
frontend/  React app        (pages, components, context, api, utils, styles)
docs/      REST API reference
```

## Security notes

- Passwords are stored only as BCrypt hashes and never appear in API responses.
- The JWT is kept in `localStorage` for simplicity; a production hardening step would be httpOnly cookies + refresh tokens.
- Payments are simulated on purpose. A real integration (Razorpay/Stripe) would run through the provider's hosted checkout so card data never touches this app.

## Roadmap

Payment gateway integration · address book · coupons · email notifications · product image upload · refresh tokens · Redis caching

## License

MIT — see [`LICENSE`](LICENSE).
