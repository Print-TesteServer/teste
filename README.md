# Factory Production Optimizer (Full Stack Test)

Industrial raw-material inventory management and production planning to maximize total revenue from the available stock.

## Tech stack

- **Backend**: Java 17, Spring Boot 3, Spring Web, Spring Data JPA
- **Frontend**: Vue 3 + Vite + Vue Router
- **Database**: H2 (relational)
- **Containers**: Docker + docker-compose (optional)

## Features

- **Raw materials CRUD**: create, update, list, delete
- **Products CRUD**: create, update, list, delete (with bill of materials / composition)
- **Production planning**: suggests the production quantities that **maximize total sales value** based on current stock
- **i18n**: Portuguese + English (Vue i18n)

## Project structure

- `backend/` Spring Boot API
- `frontend/` Vue app
- `docker-compose.yml` optional full-stack run

## Run locally (dev)

### Backend

Prerequisites:

- **JDK 17** (not only a JRE) configured via `JAVA_HOME`

From `backend/`:

```bash
./mvnw test
./mvnw spring-boot:run
```

On Windows (PowerShell):

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

API will be available at `http://localhost:8080/api`.

### Frontend

Prerequisites:

- **Node.js 18+** and **npm**

From `frontend/`:

```bash
npm install
npm run dev
```

App will be available at `http://localhost:5173`.

## Run with Docker

From repository root:

```bash
docker compose up --build
```

- Make sure **Docker Desktop is running** (Linux containers).
- Frontend (Vue app via Nginx): `http://localhost:8081`
- Backend (Spring Boot API): `http://localhost:8080/api`

After the containers are up, open `http://localhost:8081` in your browser to use the application. The frontend sends `/api` requests to the backend through the internal Docker network (see `frontend/nginx.conf`).

## Usage (high level)

- **1. Configure raw materials**: create raw materials with stock quantity and unit cost.
- **2. Configure products**: create products, set sale price and define the bill of materials (which raw materials and how much each one consumes).
- **3. Run the production plan**: go to the production planning screen and request a plan. The backend calculates the combination of product quantities that **maximizes total revenue** without exceeding current stock.
- **4. Review and adjust**: use the suggested quantities as a reference to drive real production decisions or to simulate scenarios.

## Main endpoints

- `GET /api/raw-materials`
- `POST /api/raw-materials`
- `PUT /api/raw-materials/{id}`
- `DELETE /api/raw-materials/{id}`

- `GET /api/products`
- `POST /api/products`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`

- `GET /api/production-plan`

## Tests

- **Backend unit tests** (Maven, Linux/macOS): `./mvnw test`
- **Backend unit tests** (Maven, Windows PowerShell): `.\mvnw.cmd test`
- **Frontend unit tests** (Vitest, from `frontend/`): `npm test`

