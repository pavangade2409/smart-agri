import { httpClient } from "../../../api/httpClient";
import type {
  Crop,
  CropPlanting,
  CropPlantingRequest,
  CropPlantingUpdateRequest,
} from "../../../types/crop";

export const cropApi = {
  async getAll(): Promise<Crop[]> {
    const response = await httpClient.get<{ content: Crop[] }>("/api/v1/crops");
    return response.data.content;
  },

  async getMyPlantings(): Promise<CropPlanting[]> {
    const response = await httpClient.get<CropPlanting[]>(
      "/api/v1/crops/plantings"
    );
    return response.data;
  },

  async createPlanting(request: CropPlantingRequest): Promise<CropPlanting> {
    const response = await httpClient.post<CropPlanting>(
      "/api/v1/crops/plantings",
      request
    );
    return response.data;
  },

  async updatePlanting(
    id: string,
    request: CropPlantingUpdateRequest
  ): Promise<CropPlanting> {
    const response = await httpClient.put<CropPlanting>(
      `/api/v1/crops/plantings/${id}`,
      request
    );
    return response.data;
  },

  async archivePlanting(id: string): Promise<void> {
    await httpClient.delete(`/api/v1/crops/plantings/${id}`);
  },
};
