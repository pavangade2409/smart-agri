import { httpClient } from "../../../api/httpClient";
import type { WeatherData, WeatherForecast } from "../../../types/weather";

interface BackendCurrentWeatherResponse {
    latitude?: number | null;
    longitude?: number | null;
    observedAt?: string | null;
    temperature?: number | null;
    humidity?: number | null;
    precipitation?: number | null;
    windSpeed?: number | null;
    condition?: string | null;
}

interface BackendForecastDay {
    date: string;
    temperatureMax?: number | null;
    temperatureMin?: number | null;
    precipitation?: number | null;
    precipitationProbability?: number | null;
}

interface BackendForecastResponse {
    dailyForecast?: BackendForecastDay[] | null;
}

function finiteNumber(value: number | null | undefined): number | null {
    return typeof value === "number" && Number.isFinite(value) ? value : null;
}

export const weatherApi = {
    async getCurrent(latitude: number, longitude: number): Promise<WeatherData> {
        const response = await httpClient.get<BackendCurrentWeatherResponse>(
            "/api/v1/weather/current",
            { params: { latitude, longitude } }
        );
        const current = response.data;

        return {
            location: Number.isFinite(current.latitude) && Number.isFinite(current.longitude)
                ? `${current.latitude}, ${current.longitude}`
                : null,
            temperatureCelsius: finiteNumber(current.temperature),
            humidityPercentage: finiteNumber(current.humidity),
            rainfallMm: finiteNumber(current.precipitation),
            windSpeedKmh: finiteNumber(current.windSpeed),
            weatherCondition: current.condition ?? null,
            recordedAt: current.observedAt ?? null,
        };
    },

    async getForecast(latitude: number, longitude: number): Promise<WeatherForecast[]> {
        const response = await httpClient.get<BackendForecastResponse>(
            "/api/v1/weather/forecast",
            { params: { latitude, longitude, days: 7 } }
        );
        return (response.data.dailyForecast ?? []).map((day) => ({
            date: day.date,
            temperatureMaxCelsius: finiteNumber(day.temperatureMax),
            temperatureMinCelsius: finiteNumber(day.temperatureMin),
            rainfallProbability: finiteNumber(day.precipitationProbability),
            expectedRainfallMm: finiteNumber(day.precipitation),
        }));
    },
};