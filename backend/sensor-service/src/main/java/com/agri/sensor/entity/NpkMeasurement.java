package com.agri.sensor.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.agri.sensor.enums.NpkMeasurementSource;
import com.agri.sensor.enums.SoilCropGrowthStage;
import com.agri.sensor.enums.SoilSamplingStage;
import com.agri.sensor.enums.SoilTestingSeason;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "npk_measurements")
public class NpkMeasurement {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "farm_id", nullable = false)
    private Long farmId;

    @Column(name = "crop_planting_id")
    private UUID cropPlantingId;

    @Column(name = "plot_id")
    private Long plotId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private SoilTestingSeason season;

    @Column(name = "crop_year")
    private Integer cropYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "crop_growth_stage", length = 30)
    private SoilCropGrowthStage cropGrowthStage;

    @Enumerated(EnumType.STRING)
    @Column(name = "sampling_stage", length = 30)
    private SoilSamplingStage samplingStage;

    @Column(nullable = false)
    private Double nitrogen;

    @Column(nullable = false)
    private Double phosphorus;

    @Column(nullable = false)
    private Double potassium;

    @Column(name = "ph_value")
    private Double phValue;

    @Column(name = "ec_value")
    private Double ecValue;

    @Column(name = "ec_unit", length = 20)
    private String ecUnit;

    @Column(name = "testing_method", length = 100)
    private String testingMethod;

    @Column(nullable = false, length = 20)
    private String unit;

    @Column(name = "measured_at", nullable = false)
    private OffsetDateTime measuredAt;

    @Column(name = "test_date")
    private OffsetDateTime testDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NpkMeasurementSource source;

    @Column(name = "recorded_by", nullable = false)
    private Long recordedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }

    public UUID getId() { return id; }
    public Long getFarmId() { return farmId; }
    public void setFarmId(Long farmId) { this.farmId = farmId; }
    public UUID getCropPlantingId() { return cropPlantingId; }
    public void setCropPlantingId(UUID cropPlantingId) { this.cropPlantingId = cropPlantingId; }
    public Long getPlotId() { return plotId; }
    public void setPlotId(Long plotId) { this.plotId = plotId; }
    public SoilTestingSeason getSeason() { return season; }
    public void setSeason(SoilTestingSeason season) { this.season = season; }
    public Integer getCropYear() { return cropYear; }
    public void setCropYear(Integer cropYear) { this.cropYear = cropYear; }
    public SoilCropGrowthStage getCropGrowthStage() { return cropGrowthStage; }
    public void setCropGrowthStage(SoilCropGrowthStage cropGrowthStage) { this.cropGrowthStage = cropGrowthStage; }
    public SoilSamplingStage getSamplingStage() { return samplingStage; }
    public void setSamplingStage(SoilSamplingStage samplingStage) { this.samplingStage = samplingStage; }
    public Double getNitrogen() { return nitrogen; }
    public void setNitrogen(Double nitrogen) { this.nitrogen = nitrogen; }
    public Double getPhosphorus() { return phosphorus; }
    public void setPhosphorus(Double phosphorus) { this.phosphorus = phosphorus; }
    public Double getPotassium() { return potassium; }
    public void setPotassium(Double potassium) { this.potassium = potassium; }
    public Double getPhValue() { return phValue; }
    public void setPhValue(Double phValue) { this.phValue = phValue; }
    public Double getEcValue() { return ecValue; }
    public void setEcValue(Double ecValue) { this.ecValue = ecValue; }
    public String getEcUnit() { return ecUnit; }
    public void setEcUnit(String ecUnit) { this.ecUnit = ecUnit; }
    public String getTestingMethod() { return testingMethod; }
    public void setTestingMethod(String testingMethod) { this.testingMethod = testingMethod; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public OffsetDateTime getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(OffsetDateTime measuredAt) { this.measuredAt = measuredAt; }
    public OffsetDateTime getTestDate() { return testDate; }
    public void setTestDate(OffsetDateTime testDate) { this.testDate = testDate; }
    public NpkMeasurementSource getSource() { return source; }
    public void setSource(NpkMeasurementSource source) { this.source = source; }
    public Long getRecordedBy() { return recordedBy; }
    public void setRecordedBy(Long recordedBy) { this.recordedBy = recordedBy; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
