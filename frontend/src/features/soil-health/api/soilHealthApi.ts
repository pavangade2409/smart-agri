import { httpClient } from "../../../api/httpClient";

export type NpkMeasurementSource = "FARMER_ENTRY" | "LAB_ANALYSIS" | "SENSOR";
export type SoilTestingSeason = "KHARIF" | "RABI" | "ZAID" | "OTHER";
export type SoilSamplingStage = "PRE_SOWING" | "DURING_CROP_GROWTH" | "POST_HARVEST";
export type SoilCropGrowthStage =
  | "PLANNED" | "SEEDING" | "GERMINATION" | "VEGETATIVE"
  | "FLOWERING" | "FRUITING" | "MATURING" | "HARVESTED";

export interface NpkMeasurement {
  id: string;
  farmId: number;
  plotId: number | null;
  cropPlantingId: string | null;
  season: SoilTestingSeason | null;
  cropYear: number | null;
  cropGrowthStage: SoilCropGrowthStage | null;
  samplingStage: SoilSamplingStage | null;
  nitrogen: number;
  phosphorus: number;
  potassium: number;
  phValue: number | null;
  ecValue: number | null;
  ecUnit: string | null;
  testingMethod: string | null;
  unit: string;
  testDate: string;
  source: NpkMeasurementSource;
  recordedBy: number;
}

export interface CreateNpkMeasurement {
  farmId: number;
  plotId?: number;
  cropPlantingId?: string;
  season: SoilTestingSeason;
  cropYear: number;
  cropGrowthStage: SoilCropGrowthStage;
  samplingStage: SoilSamplingStage;
  nitrogen: number;
  phosphorus: number;
  potassium: number;
  phValue?: number;
  ecValue?: number;
  ecUnit?: string;
  testingMethod: string;
  unit: string;
  testDate: string;
  source: Exclude<NpkMeasurementSource, "SENSOR">;
}

export interface SoilMeasurementFilters {
  farmId?: number;
  plotId?: number;
  cropPlantingId?: string;
  season?: SoilTestingSeason;
  cropYear?: number;
  fromDate?: string;
  toDate?: string;
}

export const soilHealthApi = {
  async getForFarm(filters: SoilMeasurementFilters): Promise<NpkMeasurement[]> {
    const response = await httpClient.get<NpkMeasurement[]>(
      "/api/v1/soil-health/measurements",
      { params: Object.fromEntries(
        Object.entries(filters).filter(([, value]) => value !== undefined && value !== "")
      ) }
    );
    return response.data;
  },

  async createMeasurement(request: CreateNpkMeasurement): Promise<NpkMeasurement> {
    const response = await httpClient.post<NpkMeasurement>(
      "/api/v1/soil-health/measurements",
      request
    );
    return response.data;
  },
};
