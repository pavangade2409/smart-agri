ALTER TABLE npk_measurements ADD COLUMN plot_id BIGINT;
ALTER TABLE npk_measurements ADD COLUMN season VARCHAR(20);
ALTER TABLE npk_measurements ADD COLUMN crop_year INTEGER;
ALTER TABLE npk_measurements ADD COLUMN crop_growth_stage VARCHAR(30);
ALTER TABLE npk_measurements ADD COLUMN sampling_stage VARCHAR(30);
ALTER TABLE npk_measurements ADD COLUMN ph_value DOUBLE PRECISION;
ALTER TABLE npk_measurements ADD COLUMN ec_value DOUBLE PRECISION;
ALTER TABLE npk_measurements ADD COLUMN ec_unit VARCHAR(20);
ALTER TABLE npk_measurements ADD COLUMN testing_method VARCHAR(100);
ALTER TABLE npk_measurements ADD COLUMN test_date TIMESTAMP WITH TIME ZONE;

UPDATE npk_measurements
SET test_date = measured_at
WHERE test_date IS NULL;

CREATE INDEX idx_npk_measurements_season_year
    ON npk_measurements (farm_id, season, crop_year, test_date);

CREATE INDEX idx_npk_measurements_plot_date
    ON npk_measurements (plot_id, test_date);
