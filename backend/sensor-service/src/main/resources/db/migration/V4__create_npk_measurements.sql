CREATE TABLE npk_measurements (
    id UUID PRIMARY KEY,
    farm_id BIGINT NOT NULL,
    crop_planting_id UUID,
    nitrogen DOUBLE PRECISION NOT NULL,
    phosphorus DOUBLE PRECISION NOT NULL,
    potassium DOUBLE PRECISION NOT NULL,
    unit VARCHAR(20) NOT NULL,
    measured_at TIMESTAMP WITH TIME ZONE NOT NULL,
    source VARCHAR(30) NOT NULL,
    recorded_by BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_npk_measurements_farm_time
    ON npk_measurements (farm_id, measured_at DESC);

CREATE INDEX idx_npk_measurements_crop
    ON npk_measurements (crop_planting_id);
