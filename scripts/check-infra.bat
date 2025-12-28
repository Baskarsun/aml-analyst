@echo off
echo Checking PostgreSQL...
docker exec framl-postgres pg_isready -U admin -d framl_bridge
if %errorlevel% neq 0 (
    echo PostgreSQL is DOWN
    exit /b 1
)
echo PostgreSQL is UP

echo Checking Neo4j...
powershell -Command "try { $response = Invoke-WebRequest -Uri http://localhost:7474 -Method Head -ErrorAction Stop; if ($response.StatusCode -eq 200) { exit 0 } else { exit 1 } } catch { exit 1 }"
if %errorlevel% neq 0 (
    echo Neo4j is DOWN
    exit /b 1
)
echo Neo4j is UP

echo Infrastructure is HEALTHY
