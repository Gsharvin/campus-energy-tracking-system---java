-- ============================================================
--  Campus Energy Intelligence System — MySQL Schema
--  Run this script once to create the database and tables.
--  Command: mysql -u root -p < schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS campus_energy
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE campus_energy;

-- ────────────────────────────────────────────────
-- Table: devices
-- Stores all registered campus devices.
-- ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS devices (
    id             INT          AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    type           ENUM('ELECTRICAL','HVAC','LIGHTING') NOT NULL,
    location       VARCHAR(120),
    watt_rating    DOUBLE       NOT NULL,
    extra_info     VARCHAR(200),
    active         TINYINT(1)   DEFAULT 1,
    installed_date VARCHAR(20),
    created_at     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ────────────────────────────────────────────────
-- Table: energy_records
-- Logs energy consumption sessions for each device.
-- ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS energy_records (
    id          INT      AUTO_INCREMENT PRIMARY KEY,
    device_id   INT      NOT NULL,
    device_name VARCHAR(100),
    device_type VARCHAR(20),
    hours_used  DOUBLE   NOT NULL,
    energy_kwh  DOUBLE   NOT NULL,
    cost_inr    DOUBLE   NOT NULL,
    notes       TEXT,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_device
        FOREIGN KEY (device_id)
        REFERENCES devices(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- ────────────────────────────────────────────────
-- Useful views
-- ────────────────────────────────────────────────

CREATE OR REPLACE VIEW v_top_consumers AS
SELECT
    d.name           AS device_name,
    d.type           AS device_type,
    d.location,
    SUM(r.energy_kwh)  AS total_kwh,
    SUM(r.cost_inr)    AS total_cost_inr,
    COUNT(r.id)        AS sessions
FROM devices d
JOIN energy_records r ON d.id = r.device_id
GROUP BY d.id, d.name, d.type, d.location
ORDER BY total_kwh DESC;


CREATE OR REPLACE VIEW v_daily_summary AS
SELECT
    DATE(recorded_at)   AS record_date,
    COUNT(*)            AS sessions,
    SUM(energy_kwh)     AS total_kwh,
    SUM(cost_inr)       AS total_cost_inr
FROM energy_records
GROUP BY DATE(recorded_at)
ORDER BY record_date DESC;
