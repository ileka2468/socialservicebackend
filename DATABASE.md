# BPS Backend - Database Setup

## Prerequisites

- Docker and Docker Compose installed
- PostgreSQL client (optional, for manual database operations)

## Initial Database Setup

The application requires a PostgreSQL database named `bps_db` to be available.
Follow these steps to set up the database:

### 1. Using the Setup Script (Recommended)

#### On Windows:

```powershell
.\setup-database.ps1
```

#### On Linux/Mac:

```bash
chmod +x ./setup-database.sh
./setup-database.sh
```

### 2. Manual Setup

If you prefer to set up the database manually:

1. Start the PostgreSQL container:

   ```
   docker-compose up -d db
   ```

2. Wait for PostgreSQL to initialize (about 10 seconds)

3. Connect to the database and create the necessary tables:

   ```
   docker exec -it <container-id> psql -U bpsdev -d bps_db
   ```

4. Execute the SQL commands to create basic tables (or use the SQL in the setup script)

## Configuration

The application is configured to connect to the database with these settings:

- Database URL: `jdbc:postgresql://localhost:5432/bps_db`
- Username: `bpsdev`
- Password: `admin123`

These settings are defined in `src/main/resources/application.properties` and can be changed if needed.

## Troubleshooting

If you encounter foreign key constraint errors related to UUID vs integer types, see `DB_SCHEMA_FIX.md`
for detailed information about the issue and its solution.

## Database Migrations

The application uses Flyway to manage database schema changes. Migrations are automatically applied when the application starts.
Migration scripts are located in `src/main/resources/db/migration/`.
