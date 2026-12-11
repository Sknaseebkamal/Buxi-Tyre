# Buxi-TyreMart

Full-stack tyre marketplace with a static customer/admin frontend, Java Spring Boot APIs, and Supabase PostgreSQL/Auth/Storage.

## Project layout

- `frontend/` - HTML/CSS/JavaScript customer and admin pages
- `backend/` - Spring Boot REST API
- `database/schema.sql` - Supabase PostgreSQL schema, RLS, and private payment-proof storage policies
- `README.md` - setup and deployment instructions

## Requirements

- Java 17+
- Maven 3.9+
- A Supabase project
- A modern browser

## 1. Create the Supabase database

1. Open the Supabase SQL Editor.
2. Run `database/schema.sql`.
3. Confirm the tables, enum types, RLS policies, `payment_settings` row, and `payment-proofs` bucket were created.

The schema uses Supabase Auth user IDs as profile IDs. The frontend must use the Supabase **anon/public** key only.

## 2. Configure Supabase Auth

In Supabase Authentication settings:

- Enable email/password sign-in.
- Configure the Site URL and redirect URLs for local and production frontend origins.
- Create an admin user and set `app_metadata.role = "admin"` for that user.

The backend reads the admin role from the JWT `app_metadata.role`, `user_metadata.role`, or `role` claim.

## 3. Configure and run the backend

Set environment variables before starting Spring Boot:

```powershell
$env:SUPABASE_DB_URL = "jdbc:postgresql://.../postgres"
$env:SUPABASE_DB_USER = "postgres"
$env:SUPABASE_DB_PASSWORD = "..."
$env:SUPABASE_JWT_JWK_SET_URI = "https://YOUR_PROJECT.supabase.co/auth/v1/.well-known/jwks.json"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:5500,http://127.0.0.1:5500"
```

For legacy Supabase JWT secret authentication, set `SUPABASE_JWT_SECRET` instead of `SUPABASE_JWT_JWK_SET_URI`.

Run:

```powershell
cd backend
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

## 4. Configure and run the frontend

Edit `frontend/js/supabase-config.js`:

- `supabaseUrl`: your Supabase project URL
- `supabaseAnonKey`: your Supabase anon/public key
- `apiBaseUrl`: your Spring Boot URL

Serve the frontend with VS Code Live Server or:

```powershell
cd frontend
python -m http.server 5500
```

Open `http://localhost:5500`.

## 5. Payment workflow

- UPI orders require a UTR or payment proof.
- Payment proof files are uploaded to the private `payment-proofs` bucket under the authenticated user's UUID.
- The backend creates the order and payment with `PENDING` status.
- An admin verifies or rejects the payment in the admin panel.
- Verified UPI payments move the order to `CONFIRMED`.
- COD remains pending until successful delivery and collection.

## 6. Deployment

- Deploy `frontend/` to Vercel or GitHub Pages.
- Deploy `backend/` to a Java hosting provider and set the environment variables.
- Update `CORS_ALLOWED_ORIGINS` and `frontend/js/supabase-config.js` with production URLs.
- Configure the Supabase Site URL and allowed redirect URLs.
- Do not expose the Supabase service-role/secret key in frontend JavaScript.

## Security

- Frontend JavaScript uses only the Supabase anon key.
- Privileged database operations run through the Spring Boot backend.
- Spring Security validates Supabase JWTs.
- Admin routes require the `ROLE_ADMIN` authority.
- PostgreSQL RLS protects customer-owned records.
- Payment proof storage is private and uses signed URLs.
