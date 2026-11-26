ALTER TABLE irrigation_zones RENAME COLUMN farm_id TO legacy_farm_id;

ALTER TABLE irrigation_zones ADD COLUMN farm_id BIGINT;

CREATE INDEX idx_irrigation_zone_farm
    ON irrigation_zones(farm_id);
