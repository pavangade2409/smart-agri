ALTER TABLE sensors RENAME COLUMN farm_id TO legacy_farm_id;

ALTER TABLE sensors ADD COLUMN farm_id BIGINT;

DROP INDEX idx_sensor_farm;

CREATE INDEX idx_sensor_farm
    ON sensors(farm_id);
