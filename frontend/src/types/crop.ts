export type CropStatus = "ACTIVE" | "INACTIVE" | "DISCONTINUED";
export type CropType = "CEREAL" | "PULSE" | "OILSEED" | "CASH_CROP" | "VEGETABLE" | "FRUIT";
export type Season = "KHARIF" | "RABI" | "SUMMER";

export interface Crop {
  id: string;
  cropCode: string;
  name: string;
  scientificName?: string;
  cropType: CropType;
  season: Season;
  durationDays: number;
  status: CropStatus;
  minPh?: number | null;
  maxPh?: number | null;
  description?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface CropClimateRequirement {
  id?: string;
  cropId: string;
  minTemperature: number;
  maxTemperature: number;
  minHumidity: number;
  maxHumidity: number;
  minRainfall: number;
  maxRainfall: number;
  waterRequirement: number;
}

export type CropGrowthStage =
  | "PLANNED"
  | "SEEDING"
  | "GERMINATION"
  | "VEGETATIVE"
  | "FLOWERING"
  | "FRUITING"
  | "MATURING"
  | "HARVESTED";

export interface CropPlanting {
  id: string;
  farmId: number;
  cropId: string;
  cropName: string;
  variety: string | null;
  area: number;
  sowingDate: string;
  growthStage: CropGrowthStage;
  harvestDate: string | null;
  harvestQuantity: number | null;
  archived: boolean;
}

export interface CropPlantingRequest {
  farmId: number;
  cropId: string;
  variety?: string;
  area: number;
  sowingDate: string;
  growthStage: CropGrowthStage;
  harvestDate?: string;
  harvestQuantity?: number;
}

export type CropPlantingUpdateRequest = Omit<CropPlantingRequest, "cropId">;