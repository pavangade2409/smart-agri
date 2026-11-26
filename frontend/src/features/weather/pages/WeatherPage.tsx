import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { getApiErrorMessage } from "../../../api/apiError";
import { ErrorMessage } from "../../../components/common/ErrorMessage";
import { LoadingSpinner } from "../../../components/common/LoadingSpinner";
import { useFarms } from "../../farm/hooks/useFarms";
import { weatherApi } from "../api/weatherApi";
import "./weather.css";

const DEFAULT_LATITUDE = 17.5;
const DEFAULT_LONGITUDE = 80.2;

function isValidCoordinatePair(latitude: number, longitude: number): boolean {
  return Number.isFinite(latitude)
    && Number.isFinite(longitude)
    && latitude >= -90
    && latitude <= 90
    && longitude >= -180
    && longitude <= 180;
}

function formatMeasurement(value: number | null, unit: string, digits = 0): string {
  return value === null ? "—" : `${value.toFixed(digits)}${unit}`;
}

function formatForecastDate(value: string): string {
  const date = new Date(`${value}T12:00:00`);
  return Number.isNaN(date.getTime())
    ? "Date unavailable"
    : date.toLocaleDateString(undefined, { weekday: "short" });
}

export function WeatherPage() {
  const farms = useFarms();
  const farmsWithCoordinates = (farms.data ?? []).filter((farm) =>
    farm.latitude !== null
    && farm.longitude !== null
    && isValidCoordinatePair(farm.latitude, farm.longitude)
  );
  const [selectedFarmId, setSelectedFarmId] = useState("");
  const [customLatitude, setCustomLatitude] = useState(String(DEFAULT_LATITUDE));
  const [customLongitude, setCustomLongitude] = useState(String(DEFAULT_LONGITUDE));
  const initialFarm = farmsWithCoordinates[0];
  const selectedFarm = farmsWithCoordinates.find((farm) =>
    farm.id === (selectedFarmId || initialFarm?.id)
  );
  const latitudeValue = selectedFarm ? String(selectedFarm.latitude) : customLatitude;
  const longitudeValue = selectedFarm ? String(selectedFarm.longitude) : customLongitude;
  const latitude = Number(latitudeValue);
  const longitude = Number(longitudeValue);
  const validCoordinates = isValidCoordinatePair(latitude, longitude);
  const canLoadWeather = farms.isFetched && validCoordinates;
  const current = useQuery({
    queryKey: ["weather", "current", latitude, longitude],
    queryFn: () => weatherApi.getCurrent(latitude, longitude),
    enabled: canLoadWeather,
  });
  const forecast = useQuery({
    queryKey: ["weather", "forecast", latitude, longitude],
    queryFn: () => weatherApi.getForecast(latitude, longitude),
    enabled: canLoadWeather,
  });
  const isLoading = current.isLoading || forecast.isLoading;
  const error = current.error ?? forecast.error;
  const farmSelection = selectedFarmId || initialFarm?.id || "custom";

  return (
    <section className="weather-page">
      <header className="weather-page__header"><div><p className="weather-page__eyebrow">Field forecast</p><h2>Weather</h2><p>Live weather conditions and a seven-day forecast for your coordinates.</p></div></header>
      <form className="weather-location" onSubmit={(event) => event.preventDefault()}>
        <label>Farm
          <select
            value={farmSelection}
            onChange={(event) => {
              const farm = farmsWithCoordinates.find((item) => item.id === event.target.value);
              setSelectedFarmId(event.target.value);
              if (farm) {
                setCustomLatitude(String(farm.latitude));
                setCustomLongitude(String(farm.longitude));
              } else if (selectedFarm) {
                setCustomLatitude(String(selectedFarm.latitude));
                setCustomLongitude(String(selectedFarm.longitude));
              }
            }}
          >
            {farmsWithCoordinates.map((farm) => <option key={farm.id} value={farm.id}>{farm.name}</option>)}
            <option value="custom">Custom coordinates</option>
          </select>
        </label>
        <label>Latitude<input type="number" step="any" min="-90" max="90" value={latitudeValue} onChange={(event) => { setSelectedFarmId("custom"); setCustomLatitude(event.target.value); }} /></label>
        <label>Longitude<input type="number" step="any" min="-180" max="180" value={longitudeValue} onChange={(event) => { setSelectedFarmId("custom"); setCustomLongitude(event.target.value); }} /></label>
      </form>
      {farms.isError && <ErrorMessage message={`Could not load farm coordinates: ${getApiErrorMessage(farms.error)}. You can enter coordinates manually.`} />}
      {!validCoordinates && <p className="weather-validation" role="alert">Enter a valid latitude (-90 to 90) and longitude (-180 to 180).</p>}
      {isLoading && <LoadingSpinner />}
      {error && <ErrorMessage message={getApiErrorMessage(error)} />}
      {current.data && forecast.data && !isLoading && !error && <>
        <article className="weather-current"><div><span>Current conditions</span><strong>{formatMeasurement(current.data.temperatureCelsius, "°C", 1)}</strong><p>{current.data.weatherCondition?.replaceAll("_", " ") ?? "Conditions unavailable"}</p></div><dl><div><dt>Humidity</dt><dd>{formatMeasurement(current.data.humidityPercentage, "%")}</dd></div><div><dt>Rain</dt><dd>{formatMeasurement(current.data.rainfallMm, " mm", 1)}</dd></div><div><dt>Wind</dt><dd>{formatMeasurement(current.data.windSpeedKmh, " km/h", 1)}</dd></div></dl></article>
        <h3 className="weather-forecast-title">Seven-day forecast</h3>
        {forecast.data.length === 0
          ? <p className="weather-forecast-empty">Forecast data is unavailable for these coordinates.</p>
          : <div className="weather-forecast">{forecast.data.map((day) => <article key={day.date}><strong>{formatForecastDate(day.date)}</strong><span>High {formatMeasurement(day.temperatureMaxCelsius, "°C", 1)}</span><small>Low {formatMeasurement(day.temperatureMinCelsius, "°C", 1)}</small><small>Rain {formatMeasurement(day.rainfallProbability, "%")}</small><small>{formatMeasurement(day.expectedRainfallMm, " mm", 1)} expected</small></article>)}</div>}
      </>}
    </section>
  );
}
