# Render deployment

The root `render.yaml` defines a Render Blueprint for the frontend, API gateway,
backend services, and PostgreSQL database. The GitHub repository can remain
private.

## Deploy

1. Commit and push the application and deployment files to the private GitHub
   repository. Do not commit `.env` files, API keys, or database credentials.
2. Sign in to <https://dashboard.render.com> with a GitHub account that can
   access the repository.
3. Select **New > Blueprint**, choose the `smart-agri` repository and the
   branch containing `render.yaml`, then review and apply the Blueprint.
   Supply one strong `JWT_SECRET` when prompted for the
   `smart-agri-shared-secrets` environment group. It must remain identical in
   auth, farm, crop, sensor, irrigation, and Farmer Agent. For OTP SMS delivery,
   also provide the three Twilio secrets described in the SMS section below.
4. Wait for the API gateway and backend services to become healthy, then open
   the frontend URL from the Render dashboard.
5. To enable farmer-agent AI features, configure `OLLAMA_BASE_URL` to a
   reachable hosted Ollama-compatible endpoint and provide the needed model.
   `TAVILY_API_KEY` is optional for web search. Never use `localhost` for a
   model service hosted separately from Render.

## Twilio SMS / OTP delivery

The auth service reads these environment variables from the
`smart-agri-shared-secrets` group used by Render:

- `TWILIO_ACCOUNT_SID`: Twilio account SID, for example `AC...`
- `TWILIO_AUTH_TOKEN`: the matching Twilio auth token
- `TWILIO_FROM_NUMBER`: a Twilio SMS-enabled phone number in E.164 format,
  for example `+15551234567`

Do not commit auth tokens to the repository. In the Render dashboard, open
`smart-agri-shared-secrets`, add each value, and redeploy `smart-agri-auth`.
You can also set the variables locally before starting the auth service:

```powershell
$env:TWILIO_ACCOUNT_SID = "AC..."
$env:TWILIO_AUTH_TOKEN = "YOUR_TWILIO_AUTH_TOKEN"
$env:TWILIO_FROM_NUMBER = "+15551234567"
cd backend\auth-service
mvn spring-boot:run
```

After configuration, send an OTP to a phone number verified by your Twilio
account when the account is in trial mode. The destination is normalized with
`OTP_COUNTRY_CODE`, which defaults to `+91`.

## Production database and sensor service

The sensor service now has a `production` Spring profile that connects to
PostgreSQL using `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, and
`POSTGRES_PASSWORD`. Render wires these values from `smart-agri-db` and starts
the service with `SPRING_PROFILES_ACTIVE=production`. The database password
and shared JWT secret are supplied by Render; do not put credentials in the
repository or frontend. The default JDBC pool is capped at five connections
per sensor-service instance; adjust it only after checking the database plan's
connection limit and the number of running instances.

Flyway applies sensor migrations V1 through V5 during startup; Hibernate is
configured to validate the resulting schema. Do not manually edit production
tables or baseline the schema. Before enabling the production profile:

1. Select a non-expiring PostgreSQL plan appropriate for the app's workload.
   The current Blueprint declares a free database for development and that
   plan expires; the Blueprint does not select or purchase a paid plan.
2. Verify a recent recoverable database backup exists. A shared database
   backup can include auth, crop, and Agent data as well as sensor data.
3. Deploy the build to staging first. Confirm the application connects using
   the production profile, and verify `flyway_schema_history` shows V1–V5
   successful on PostgreSQL before exercising the APIs.
4. Run the staging workflow described below, then schedule production only
   after a restore test and rollback plan are complete.

### Preserve the existing H2 database

Changing the Render service from its H2 default to PostgreSQL does not copy
records from an existing H2 file. Stop the sensor service before making a
file-level backup so the database is not being written while copied. From the
repository root in PowerShell, for a local H2 database:

```powershell
New-Item -ItemType Directory -Force .\backups | Out-Null
Copy-Item .\backend\sensor-service\data\sensordb.mv.db `
  (".\backups\sensordb-{0}.mv.db" -f (Get-Date -Format "yyyyMMdd-HHmmss"))
Get-FileHash .\backups\sensordb-*.mv.db -Algorithm SHA256
```

Keep the backup in approved encrypted storage outside source control. The H2
file backup is a recovery copy, not a PostgreSQL import. Existing sensor rows
with legacy UUID farm IDs must be mapped only after their farm association is
verified; do not assign those rows to numeric farms by guesswork. The Render
sensor service previously used ephemeral H2, so no deployed H2 records are
automatically available for import.

### Backup and restore operations

Choose a database plan that supports the required managed backup/point-in-time
recovery, and configure its automated backup/retention policy in the database
provider dashboard. Verify the last successful backup and retention after
deployments. The free Render database declared in `render.yaml` expires and is
not suitable as the production backup target.

For an additional portable logical backup, install PostgreSQL client tools on
the operator workstation, obtain the database host/name/user from the provider
secret manager, and run from PowerShell. `-W` prompts securely for the
password; do not put it in command history:

```powershell
$backup = Join-Path $PWD ("backups\smart-agri-{0}.dump" -f (Get-Date -Format "yyyyMMdd-HHmmss"))
New-Item -ItemType Directory -Force (Split-Path $backup) | Out-Null
pg_dump --password --format=custom --no-owner --no-acl --host $env:DB_HOST `
  --port $env:DB_PORT --username $env:DB_USER --dbname $env:DB_NAME `
  --file $backup --verbose
if ($LASTEXITCODE -ne 0) { throw "pg_dump failed; do not treat this backup as valid." }
Get-FileHash $backup -Algorithm SHA256
pg_restore --list $backup | Select-Object -First 20
```

At least once before production, provision an isolated, empty restore-test
database (never point restore commands at the live database), then:

```powershell
createdb --password --host $env:RESTORE_DB_HOST --port $env:RESTORE_DB_PORT `
  --username $env:RESTORE_DB_USER $env:RESTORE_DB_NAME
if ($LASTEXITCODE -ne 0) { throw "Could not create the isolated restore-test database." }
pg_restore --password --exit-on-error --no-owner --no-acl `
  --host $env:RESTORE_DB_HOST --port $env:RESTORE_DB_PORT `
  --username $env:RESTORE_DB_USER --dbname $env:RESTORE_DB_NAME $backup
if ($LASTEXITCODE -ne 0) { throw "Restore test failed." }
```

Verify the restored schema, `flyway_schema_history`, expected record counts,
and application read/write behavior before marking the restore test complete.
Record the backup checksum, test date, restore target, and result in the
operations log without recording credentials or personal data.

Configure provider alerts for database availability, storage/connection
capacity, backup failures, and service health in the deployment dashboard.
The sensor service exposes Actuator health and metrics; restrict metrics
visibility to trusted operators and do not add request bodies, tokens, or
personal farm details to logs.

### Staging acceptance and rollback

Using two separate farmer accounts in staging:

1. Create a soil test linked to an owned farm, field, and crop planting. Read
   it back, filter by farm/field/crop/season/year/date, and compare only tests
   with the same unit and testing method.
2. Confirm test date, source, sampling stage, crop stage, season, and historical
   values survive an application restart.
3. As the second farmer, attempt to query the first farmer's farm and field.
   Requests must not reveal that farmer's measurement records.
4. Temporarily make farm/crop services unavailable in staging. Ownership
   verification must fail explicitly (service unavailable), never save or
   return a success-shaped response.
5. Ask Farmer Agent about a saved old test. Confirm its answer identifies the
   actual test date/source and does not present it as a current test or infer
   N/P/K/EC deficiencies from missing crop targets.

Keep the prior application image/version and a verified database backup. V5
is additive and fills the new `test_date` from existing `measured_at`; if a
deployment must be rolled back, redeploy the previous app only after confirming
it validates against the migrated schema. Do not try to reverse Flyway
migrations manually. If data or schema recovery is needed, restore the verified
backup to a separate database, validate it, and perform a controlled cutover.

## Free-tier limitations

- Free web services sleep after 15 minutes without traffic. A cold start may
  take about a minute; the frontend uses a two-minute API timeout for testing.
- Render's 750 free instance hours are shared across free web services, so
  continuous activity across this multi-service deployment can use the
  allowance quickly.
- The free PostgreSQL database is limited to 1 GB and expires after 30 days.
  Export needed data before expiry; do not use this deployment for production
  or important data. Upgrade/select an appropriate plan in Render before any
  production use.
- The Render crop and sensor services use their `production` profiles and the
  shared PostgreSQL database. Farm and irrigation still use H2; their data can
  be lost when a free service restarts or redeploys.
- Sensor migration V3 preserves existing UUID farm IDs, but those legacy
  sensor rows are not exposed to farmers until each is mapped to a verified
  numeric farm ID.
- Sensor migration V4 adds persistent NPK measurement records; V5 adds season,
  crop year, field, crop growth/sampling stage, test date, pH, EC, and testing
  method while preserving earlier values and backfilling their test date. The
  Soil Health page stores farmer-entered or lab-analysis results through the
  API gateway. Sensor-originated NPK ingest is intentionally rejected until a
  trusted device-ingestion flow is configured.
- Irrigation migration V4 likewise preserves historical UUID farm IDs and
  only returns or operates farmer zones with a verified numeric farm mapping.
- The Farmer Agent expects the PostgreSQL `vector` extension and a reachable
  Ollama-compatible service. Configure `OLLAMA_BASE_URL` to a hosted endpoint;
  local `localhost` will not work from Render.
- Service and frontend URLs are public, but the source repository stays
  private. Keep Twilio credentials in Render's secret settings if SMS OTP is
  enabled; do not commit credentials.

## Database options

The local crop-service and sensor-service defaults are file-backed H2. The
Render blueprint enables their production profiles, which use PostgreSQL
environment variables from the shared Render database. Farm and irrigation
have not yet been migrated to PostgreSQL, and auth/Farmer Agent tables are
still Hibernate-managed rather than versioned by Flyway. Back up data before
deploying schema changes.

The crop service uses its own `crop_flyway_schema_history` table because the
PostgreSQL database is shared by multiple services. On first startup, it
baselines the existing schema at version 0 and applies idempotent migrations
V1–V3; existing tables are preserved, and missing tables are created. Hibernate
validation still checks that the resulting schema matches the crop entities.

The NPK API is served by the existing sensor service and gateway:
`POST /api/v1/soil-health/measurements` records a measurement, and
`GET /api/v1/soil-health/measurements` supports farm, field, crop planting,
season, crop year, and date-range filters. Optional field and crop-planting
associations are checked against the farm and crop services. The sensor service
therefore needs `FARM_SERVICE_HOST` and `CROP_SERVICE_HOST` configured alongside
the shared JWT secret. Comparisons require matching units and testing methods.
Crop pH guidance uses catalog pH ranges where available; the catalog does not
currently define N/P/K or EC crop targets, so those deficiency assessments are
intentionally not generated.