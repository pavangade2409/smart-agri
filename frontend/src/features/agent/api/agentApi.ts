import { httpClient } from "../../../api/httpClient";

export interface AgentRequest {
  farmId?: number;
  conversationId?: string;
  message: string;
  language?: "en" | "te";
}

export interface AgentResponse {
  conversationId: string;
  answer: string;
  recommendation: string;
  source: string;
  webResearchAvailable?: boolean;
  webSources?: Array<{
    title: string;
    url: string;
    publishedDate?: string;
  }>;
}

export const agentApi = {
  async ask(request: AgentRequest): Promise<AgentResponse> {
    const response = await httpClient.post<AgentResponse>(
      "/api/farmer-agent/ask",
      request
    );
    return response.data;
  },
};
