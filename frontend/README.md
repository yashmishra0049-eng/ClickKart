# ClickKart – Frontend

React 19 + Vite storefront for the ClickKart Spring Boot API (see `../docs/API.md`).

**Features:** product catalogue with search / filters / sort / pagination (URL-driven), product pages with reviews,
guest + server cart (guest cart merges on login), wishlist, checkout with simulated payment, order history with
tracking and cancellation, admin dashboard (stats, product CRUD, order status), light/dark theme.

## Run

```bash
cp .env.example .env     # set VITE_API_URL if the API isn't on localhost:8080
npm install
npm run dev              # http://localhost:5173
```

Other scripts: `npm run build`, `npm run preview`, `npm run lint`.

## Docker

```bash
docker build -t clickkart-frontend --build-arg VITE_API_URL=http://localhost:8080/api .
docker run -p 3000:80 clickkart-frontend
```

## Structure

`src/api` (fetch client + endpoints) · `src/context` (auth, cart, wishlist, theme, toasts) · `src/components` · `src/pages` · `src/utils` · `src/styles`

No secrets live in this project: the only config is the public API URL. The JWT is kept in `localStorage`
(fine for a demo; use httpOnly cookies for a production hardening step).
