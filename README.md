# CineBook — Full-Stack Movie Ticket Booking System

CineBook is a full-stack cinema discovery and ticket booking platform built with **React + TypeScript + Tailwind CSS**, **Java 25 + Spring Boot 3.5**, **MySQL 8.4**, and **Docker Compose**.

## Application URLs
- **Frontend (React + Nginx):** http://localhost:3000
- **Backend REST API:** http://localhost:8080
- **Swagger / OpenAPI UI:** http://localhost:8080/swagger-ui.html

## Quick Start with Docker Compose
1. Ensure **Docker Desktop** is running on your machine.
2. Review `.env` (already initialized from `.env.example`; update passwords/JWT secret as needed).
3. Build and start all three containers (`cinebook-mysql`, `cinebook-backend`, `cinebook-frontend`):
   ```bash
   docker compose up --build -d
   ```
4. Check container status:
   ```bash
   docker compose ps
   ```
5. Shut down containers (preserving MySQL data volume):
   ```bash
   docker compose down
   ```
   To reset the database completely as well:
   ```bash
   docker compose down -v
   ```

## Demo Credentials
- **Admin Dashboard Login:** `admin@cinebook.com` / `Admin@123` (or values configured in `.env`)
- **Sample Customer Login:** `aarav@cinebook.com` / `Customer@123`
- **New Customers:** Register directly on `/register`.

## MySQL Workbench Connection Instructions
Connect directly to the Dockerized MySQL 8.4 database from MySQL Workbench on Windows without installing a separate local MySQL server:
- **Connection Name:** CineBook Local Docker
- **Hostname:** `127.0.0.1`
- **Port:** `3307` (override with `MYSQL_PORT` if needed)
- **Username:** Value of `MYSQL_USERNAME` in `.env` (default: `root`)
- **Password:** Value of `MYSQL_PASSWORD` in `.env` (default: `cinebook_root_pass`)
- **Default Schema:** `cinebook_db`

## Promotional Coupons (Seeded)
- `CINE10` — 10% off on orders above Rs. 300 (max Rs. 150)
- `FIRST50` — Flat Rs. 50 off on orders above Rs. 200
- `MOVIE20` — 20% off on orders above Rs. 500 (max Rs. 250)
