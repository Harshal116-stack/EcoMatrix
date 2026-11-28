# Ecomatrix — Spring Boot Edition

Spring Boot + Thymeleaf + Hibernate (Spring Data JPA) + Spring Security
rebuild of the Ecomatrix marketplace. Same visual design (CSS reused
as-is), backed by a real database.

## What's implemented

| Area | Covered |
|---|---|
| Auth | Register (role picker), login (Spring Security, BCrypt), role-based redirect, logout |
| Farmer | Dashboard (with onboarding prompt for new farmers), Getting Started tutorial, upload product **with photo**, my listings, product details, received bids (accept/reject), sales history, printable Report, notifications, profile |
| Company | Dashboard, marketplace (photo thumbnails, category filter), product details + bid form, my bids, purchase history, requirement board, sustainability, printable Report, notifications, profile |
| Admin | Dashboard, farmer verification, company verification, product management, **bid oversight** (cancel disputed bids), **requirement oversight**, **transaction oversight** (correct payment status), **platform settings** (Green Credit rules), printable platform Report |

Accepting a bid is a real transaction: marks the product sold, creates
a `Purchase`, rejects every other pending bid on that product, and
updates the farmer's earnings and the company's carbon-saved / Green
Credit — all inside one `@Transactional` method (`BidService.accept`).

Product photos upload to `./uploads/products/` (outside the jar, so
they survive rebuilds) and are served at `/uploads/products/<file>`.

## 1. Prerequisites
- JDK 17+
- Eclipse IDE for Enterprise Java and Web Developers (or plain Java
  Developers edition — Maven/m2e is built in either way)
- No MySQL needed to start — H2 (file-based) is the default.

## 2. Import into Eclipse
1. Unzip this project.
2. **File → Import... → Maven → Existing Maven Projects**, browse to
   the unzipped folder (the one with `pom.xml`), **Finish**.
3. Wait for dependencies to download (bottom-right progress bar).
4. If you see red error markers: right-click project → **Maven →
   Update Project...** → check **Force Update** → OK.

## 3. Run it
1. `src/main/java → com.ecomatrix → EcomatrixApplication.java`
2. Right-click → **Run As → Java Application**.
3. Once you see `Started EcomatrixApplication`, open
   **http://localhost:8080**.
4. Demo logins (password `password123` for all):
   - Farmer: `ramesh@ecomatrix.demo`
   - Company: `greenfuel@ecomatrix.demo`
   - Admin: `admin@ecomatrix.demo`

The H2 database file is created automatically at `./data/` on first
run and persists across restarts. Browse it live at
**http://localhost:8080/h2-console** (JDBC URL
`jdbc:h2:file:./data/ecomatrixdb`, user `sa`, no password).

## 4. Switching to MySQL (optional)
1. `CREATE DATABASE ecomatrix;`
2. In `application.properties`, comment the H2 block, uncomment the
   MySQL block, fill in your credentials.
3. Re-run — Hibernate creates the tables automatically.

## 5. Project structure
```
src/main/java/com/ecomatrix/
├── EcomatrixApplication.java
├── config/      SecurityConfig, CustomUserDetails(Service), DataSeeder,
│                GlobalModelAdvice, WebConfig (serves /uploads/**)
├── entity/      User, Product, Bid, Purchase, Notification, Requirement,
│                PlatformSettings + enums (Role, ProductStatus, BidStatus, PaymentStatus)
├── repository/  Spring Data JPA interfaces
├── service/     Business logic (BidService.accept is the core workflow)
├── dto/         Form-backing objects with @Valid annotations
└── controller/  HomeController, AuthController, FarmerController,
                 CompanyController, AdminController

src/main/resources/
├── application.properties
├── templates/
│   ├── fragments/layout.html   shared head/sidebar(x3)/topbar, via th:replace
│   ├── farmer/, company/, admin/
│   └── index.html, login.html, register.html, about.html, contact.html
└── static/
    ├── css/    same design-system CSS as the static prototype
    └── js/     shell.js (sidebar/topbar interactivity)
```

## 6. Extending it
Every page follows: **repository method → service method → controller
`@GetMapping`/`@PostMapping` → template**. Copy an existing page in the
same role folder as a starting point, and add a link to it in the
matching `sidebarFarmer`/`sidebarCompany`/`sidebarAdmin` fragment in
`fragments/layout.html`.

## 7. Common Eclipse issues
- **Port 8080 in use** — stop the previous run, or change `server.port`.
- **Red squiggly under Spring/Jakarta imports** — Maven dependencies
  still downloading; right-click → Maven → Update Project.
- **Template edits not showing** — `spring.thymeleaf.cache=false` is
  already set, so a browser refresh picks up template changes; Java
  changes need a restart (or install Spring Tools 4 for hot reload).
- **A page throws a Thymeleaf parsing error** — almost always a stray
  tag directly under `<html>`, outside both `<head>` and `<body>`
  (e.g. a `<style>` block placed after `<head>...</head>` instead of
  inside it). Every page here nests `<style>` inside `<head>...</head>`
  for exactly this reason.
