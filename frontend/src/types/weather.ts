export interface WeatherData {
  location: string | null;
  temperatureCelsius: number | null;
  humidityPercentage: number | null;
  rainfallMm: number | null;
  windSpeedKmh: number | null;
  weatherCondition: string | null;
  recordedAt: string | null;
}

export interface WeatherForecast {
  date: string;
  temperatureMaxCelsius: number | null;
  temperatureMinCelsius: number | null;
  rainfallProbability: number | null;
  expectedRainfallMm: number | null;
}
