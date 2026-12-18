
-- 1. Database identity and version

SELECT
    current_database() AS database_name,
    current_user AS connected_user,
    version();


-- 2. Important configuration settings

SELECT name, setting, unit
FROM pg_settings
WHERE name IN (
    'shared_buffers',
    'work_mem',
    'max_connections',
    'maintenance_work_mem'
)
ORDER BY name;


-- 3. Database size

SELECT
    current_database() AS database_name,
    pg_size_pretty(
        pg_database_size(current_database())
    ) AS database_size;


-- 4. Application tables and storage usage

SELECT
    n.nspname AS schema_name,
    c.relname AS table_name,
    pg_size_pretty(
        pg_total_relation_size(c.oid)
    ) AS total_size
FROM pg_class c
JOIN pg_namespace n
    ON n.oid = c.relnamespace
WHERE n.nspname IN ('sales', 'inventory')
  AND c.relkind = 'r'
ORDER BY pg_total_relation_size(c.oid) DESC;


-- 5. Active database sessions

SELECT
    pid,
    usename,
    application_name,
    state,
    wait_event_type,
    wait_event,
    query_start,
    LEFT(query, 150) AS query
FROM pg_stat_activity
WHERE datname = current_database()
  AND pid <> pg_backend_pid()
ORDER BY query_start;


-- 6. Blocked sessions and blocking PIDs

SELECT
    pid AS blocked_pid,
    pg_blocking_pids(pid) AS blocking_pids,
    wait_event_type,
    wait_event,
    LEFT(query, 150) AS blocked_query
FROM pg_stat_activity
WHERE datname = current_database()
  AND cardinality(pg_blocking_pids(pid)) > 0;


-- 7. Database transaction statistics

SELECT
    datname,
    numbackends,
    xact_commit,
    xact_rollback,
    blks_read,
    blks_hit,
    deadlocks
FROM pg_stat_database
WHERE datname = current_database();
