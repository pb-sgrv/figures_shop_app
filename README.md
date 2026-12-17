# Shop App

Educational online shop with a separate Python recommendation service.
Work in progress, intended for local demonstration, not production use.

## Stack

Java 21, Spring Boot 2.7, Spring Security, JPA/Hibernate, PostgreSQL,
HTML/CSS/JavaScript. Recommendations use a separate Flask/NumPy ART-1 service.

## Features

- Customer registration, login and role-based administration.
- Product catalog, categories, cart and order history.
- Administrator product editing and account creation.
- Viewing-history export and experimental product recommendations.
- Checkout is simulated; no real payments are processed.

## Local setup

1. Install JDK 21 and PostgreSQL. Create an empty database named `shop_app_db`.
2. Set `DB_PASSWORD` in your environment or IntelliJ run configuration.
   Optional variables: `DB_URL`, `DB_USERNAME`, `SERVER_PORT` (default: 8080).
3. Run from this project directory:

```bash
./mvnw spring-boot:run
```

Open http://localhost:8080/login.html (or the port you configured).
Once Hibernate has created the tables, import the optional demo catalog:

```bash
psql -h localhost -U postgres -d shop_app_db -f demo/catalog.sql
```

This adds the six featured products in two categories using the bundled photos.
Prices and stock are examples. Repeating the import preserves existing cards.
The import also adds seven countries and 28 cities for registration
(20 in Russia and 8 in Belarus). New manufacturers currently default to `США`.

For private overrides, create `src/main/resources/application-local.yml`
using `application-local.example.yml` as a template. The local file is ignored
by Git. Keep the working directory set to this project folder.

## First administrator

If no administrator exists, set `INITIAL_ADMIN_LOGIN` and
`INITIAL_ADMIN_PASSWORD` in the run configuration and restart Spring.
Log in with these credentials, then remove the variables from the configuration.
The account remains in PostgreSQL. An existing login is not promoted or reset.

## Recommendations

Start the separate Python project following its README. By default Spring calls
`http://127.0.0.1:5000/recommend`; override with `RECOMMENDATION_SERVICE_URL`.
As a signed-in administrator, send `POST /recommendation/export-user-vectors`.
It writes `data/user_views.json`, which can be used to train the Python model.
Restart the Python service after training.

## Checks

```bash
./mvnw -DskipTests package
./mvnw -Dtest=InitialAdminTest test
```

The administrator test uses mocked repositories. The existing full context
test requires a configured local PostgreSQL database.

## Limitations

- No sample accounts, viewing history, migrations or one-command setup yet.
- Recommendation vectors require the same product catalog during training
  and prediction. Catalog changes require rebuilding the model.
- Inventory updates are not protected against simultaneous checkouts.
- CSRF protection is currently disabled; do not expose this application
  to real users. Authentication and validation still need further review.
- The six collectible characters, studio views and banners are fictional
  AI-generated demo artwork. No real products are offered for sale.

## Private files

Local passwords, IDE settings, generated user-history data, build output and
database contents are not included. Never commit database dumps or real users'
data. GitHub hosts the source code, not the database or running application.
