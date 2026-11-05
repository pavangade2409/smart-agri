package com.agri.crop.entity;

import com.agri.crop.enums.CropGrowthStage;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "crop_plantings")
public class CropPlanting {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "farmer_id", nullable = false)
    private Long farmerId;

    @Column(name = "farm_id", nullable = false)
    private Long farmId;

    @Column(name = "crop_id", nullable = false)
    private UUID cropId;

    @Column(length = 100)
    private String variety;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal area;

    @Column(name = "sowing_date", nullable = false)
    private LocalDate sowingDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "growth_stage", nullable = false, length = 30)
    private CropGrowthStage growthStage;

    @Column(name = "harvest_date")
    private LocalDate harvestDate;

    @Column(name = "harvest_quantity", precision = 14, scale = 2)
    private BigDecimal harvestQuantity;

    @Column(nullable = false)
    private boolean archived;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (growthStage == null) {
            growthStage = CropGrowthStage.PLANNED;
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public Long getFarmerId() { return farmerId; }
    public void setFarmerId(Long farmerId) { this.farmerId = farmerId; }
    public Long getFarmId() { return farmId; }
    public void setFarmId(Long farmId) { this.farmId = farmId; }
    public UUID getCropId() { return cropId; }
    public void setCropId(UUID cropId) { this.cropId = cropId; }
    public String getVariety() { return variety; }
    public void setVariety(String variety) { this.variety = variety; }
    public BigDecimal getArea() { return area; }
    public void setArea(BigDecimal area) { this.area = area; }
    public LocalDate getSowingDate() { return sowingDate; }
    public void setSowingDate(LocalDate sowingDate) { this.sowingDate = sowingDate; }
    public CropGrowthStage getGrowthStage() { return growthStage; }
    public void setGrowthStage(CropGrowthStage growthStage) { this.growthStage = growthStage; }
    public LocalDate getHarvestDate() { return harvestDate; }
    public void setHarvestDate(LocalDate harvestDate) { this.harvestDate = harvestDate; }
    public BigDecimal getHarvestQuantity() { return harvestQuantity; }
    public void setHarvestQuantity(BigDecimal harvestQuantity) { this.harvestQuantity = harvestQuantity; }
    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
