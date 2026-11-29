# ClickKart

A full-stack e-commerce web application inspired by platforms like Amazon and Flipkart. ClickKart allows users to browse products, search and filter the catalogue, manage carts and wishlists, place orders, and track purchases. It also includes an admin dashboard for managing products and orders.

## Tech Stack

### Backend
- Java 17
- Spring Boot 3.5
- Spring Security
- JWT Authentication
- Spring Data JPA
- H2 Database / MySQL
- Maven

### Frontend
- React 19
- Vite
- React Router
- JavaScript
- CSS

### Tools & Deployment
- Git and GitHub
- Docker and Docker Compose
- Swagger / OpenAPI

## Features

### 1. Shopping Experience
- Browse and explore the product catalogue.
- Search products by name.
- Filter products by category and brand.
- Filter products using a price range.
- Sort products and navigate through paginated results.
- View detailed product information, including MRP, discounted price, stock availability, ratings, and reviews.
- Add products to the shopping cart.
- Add and remove products from the wishlist.
- Merge the guest cart with the user's server-side cart after login.
- Update cart quantities and manage cart items.
- Checkout with simulated Cash on Delivery (COD), UPI, and Card payment options.
- Free shipping on orders above ₹499.
- View order history and individual order details.
- Cancel eligible orders, with stock restored accordingly.

### 2. Product Reviews
- Users can submit product ratings and reviews.
- Each user can maintain one editable review per product.
- Product ratings and reviews are displayed with product details.

### 3. Admin Dashboard
- Admin dashboard with store statistics.
- Add, update, and delete products.
- Manage product information and inventory.
- View and manage customer orders.
- Update order statuses through supported status transitions.

### 4. Security & Engineering
- Stateless authentication using JWT.
- Password hashing using BCrypt.
- Role-based authorization with USER and ADMIN roles.
- Server-side price calculation to avoid trusting client-submitted prices.
- Transactional order processing.
- Optimistic locking for inventory-related operations.
- Ownership checks for user-specific resources.
- Request validation and structured JSON error responses.
- Configurable CORS allow-list.
- Swagger API documentation.
- Health endpoint.
- Frontend lazy-loaded routes and error boundary.
- Backend and frontend tests.
- Docker support for containerized setup.

## Getting Started

Follow the steps below to run ClickKart locally.

### Prerequisites

Install the following before starting:

- Java JDK 17 or later
- Node.js and npm
- Git

Docker is optional. The application can also be run locally without Docker.

### 1. Clone the Repository

```bash
git clone https://github.com/yashmishra0049-eng/ClickKart.git
cd ClickKart
```

### 2. Start the Backend

Open the first terminal in the project root directory.

**Windows PowerShell:**

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
cd backend
./mvnw spring-boot:run
```

The backend will start at:

`http://localhost:8080`

Keep this terminal running.

### 3. Start the Frontend

Open a **second terminal** in the project root directory. Do not close the backend terminal.

**Windows PowerShell:**

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

**Linux / macOS:**

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

The frontend will start at:

`http://localhost:5173`

Open the frontend URL in your browser to use ClickKart.

**Important:** Both backend and frontend terminals must remain running while using the application.

## Demo Account

The project includes a demo administrator account for local testing.

| Role | Email | Password |
|---|---|---|
| Admin | admin@clickkart.dev | Admin@123 |

You can register a new customer account through the application.

The demo account is intended for local evaluation. Do not reuse these demo credentials in a public production deployment.

## API Documentation

Swagger UI:

`http://localhost:8080/swagger-ui.html`

Additional API documentation is available in:

`docs/API.md`

## Docker Setup

Docker is an alternative way to run the application. Make sure Docker Desktop is installed and running.

From the project root:

```bash
cp .env.example .env
docker compose up --build
```

On Windows PowerShell, use:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

The configured services are available at:

- Frontend: `http://localhost:3000`
- Backend API: `http://localhost:8080`

## Environment Configuration

The project uses environment variables for configurable application settings.

| Variable | Purpose |
|---|---|
| `JWT_SECRET` | Secret used for JWT signing |
| `SPRING_PROFILES_ACTIVE` | Selects the Spring application profile |
| `DB_URL` | Database connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `ADMIN_EMAIL` | Configured administrator email |
| `ADMIN_PASSWORD` | Configured administrator password |
| `CORS_ORIGINS` | Allowed frontend origins |
| `SEED_DATA` | Controls demo data initialization |
| `VITE_API_URL` | Backend API URL used by the frontend |

Use `.env.example` as the configuration template. Keep actual credentials and private environment files out of version control.

## Running Tests

### Backend

From the project root:

```bash
cd backend
./mvnw verify
```

On Windows PowerShell:

```powershell
cd backend
.\mvnw.cmd verify
```

### Frontend

Open another terminal from the project root:

```bash
cd frontend
npm install
npm run lint
npm run build
```

## Project Structure

```text
ClickKart/
│
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── mvnw
│
├── frontend/
│   ├── src/
│   ├── public/
│   └── package.json
│
├── docs/
│   └── API.md
│
├── .github/
├── .env.example
├── .gitignore
├── docker-compose.yml
├── LICENSE
└── README.md
```

## Security Notes

- Passwords are stored using BCrypt hashing.
- Authentication is handled using JWT.
- Role-based access control separates customer and administrator operations.
- Product prices are validated and calculated on the server.
- Sensitive configuration is managed through environment variables.
- Actual secrets and local `.env` files should never be committed to GitHub.
- Payment options currently simulate the checkout process; no real payment is processed.

**Production considerations:** JWT storage currently uses browser localStorage. For a production deployment, consider secure HttpOnly cookies, refresh-token handling, rate limiting, production-grade secret management, and additional security testing. Demo accounts and seed data should also be disabled or replaced.

## Future Improvements

- Integration with a real payment gateway such as Razorpay or Stripe.
- Secure payment verification and transaction handling.
- Email notifications for order updates.
- Product recommendations.
- Advanced analytics for administrators.
- Improved production authentication and session management.
- Cloud deployment and monitoring.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
