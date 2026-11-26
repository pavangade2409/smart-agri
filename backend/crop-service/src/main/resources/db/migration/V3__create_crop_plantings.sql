CREATE TABLE IF NOT EXISTS crop_plantings (
    id UUID PRIMARY KEY,
    farmer_id BIGINT NOT NULL,
    farm_id BIGINT NOT NULL,
    crop_id UUID NOT NULL,
    variety VARCHAR(100),
    area NUMERIC(12, 2) NOT NULL,
    sowing_date DATE NOT NULL,
    growth_stage VARCHAR(30) NOT NULL,
    harvest_date DATE,
    harvest_quantity NUMERIC(14, 2),
    archived BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_crop_plantings_catalog_crop
        FOREIGN KEY (crop_id) REFERENCES crops(id) ON DELETE RESTRICT,
    CONSTRAINT chk_crop_plantings_area CHECK (area > 0),
    CONSTRAINT chk_crop_plantings_harvest_quantity
        CHECK (harvest_quantity IS NULL OR harvest_quantity >= 0),
    CONSTRAINT chk_crop_plantings_harvest_date
        CHECK (harvest_date IS NULL OR harvest_date >= sowing_date)
);

CREATE INDEX IF NOT EXISTS idx_crop_plantings_farmer_active
    ON crop_plantings (farmer_id, archived, sowing_date);

CREATE INDEX IF NOT EXISTS idx_crop_plantings_farm
    ON crop_plantings (farm_id);
