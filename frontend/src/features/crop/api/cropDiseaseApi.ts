import { httpClient } from "../../../api/httpClient";

export interface CropDiseaseResponse {
  requestId?: string;
  crop: string;
  growthStage?: string;
  answer: string;
  imageAnalysis?: {
    detectedIssue?: string | null;
    confidence?: number | null;
    severity?: string | null;
    likelyCause?: string | null;
    visualSymptoms?: string[];
  };
  analysis?: {
    detectedIssue?: string | null;
    confidence?: number | null;
    severity?: string | null;
  };
  recommendation?: {
    problem?: string | null;
    cause?: string | null;
    immediateActions?: string[];
    actions?: string[];
    activeIngredient?: string | null;
    product?: string | null;
    dose?: string | null;
    applicationMethod?: string | null;
    safetyInstructions?: string | null;
    recoveryPlan?: string[];
  };
}

export const cropDiseaseApi = {
  async analyze(input: {
    image: File;
    crop: string;
    cropVariety?: string;
    growthStage?: string;
    latitude?: number;
    longitude?: number;
    language: "en" | "te";
    question?: string;
  }): Promise<CropDiseaseResponse> {
    const form = new FormData();
    form.append("image", input.image);
    form.append("crop", input.crop);
    if (input.cropVariety) form.append("cropVariety", input.cropVariety);
    if (input.growthStage) form.append("growthStage", input.growthStage);
    if (input.latitude !== undefined) form.append("latitude", String(input.latitude));
    if (input.longitude !== undefined) form.append("longitude", String(input.longitude));
    form.append("language", input.language);
    if (input.question) form.append("question", input.question);

    const response = await httpClient.post<CropDiseaseResponse>(
      "/api/farmer-agent/analyze", form, {
        headers: { "Content-Type": "multipart/form-data" },
      }
    );
    return response.data;
  },
};
