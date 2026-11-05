import { useQuery } from "@tanstack/react-query";
import { farmApi } from "../../farm/api/farmApi";
import { cropApi } from "../../crop/api/cropApi";
import { sensorApi } from "../../sensor/api/sensorApi";
import { irrigationApi } from "../../irrigation/api/irrigationApi";
import { weatherApi } from "../../weather/api/weatherApi";

export const useDashboard = () => {
  const farmsQuery = useQuery({
    queryKey: ["farms"],
    queryFn: farmApi.getAll,
  });

  const cropsQuery = useQuery({
    queryKey: ["crops"],
    queryFn: cropApi.getAll,
  });

  const cropPlantingsQuery = useQuery({
    queryKey: ["crop-plantings"],
    queryFn: cropApi.getMyPlantings,
  });

  const sensorsQuery = useQuery({
    queryKey: ["sensors"],
    queryFn: sensorApi.getAll,
  });

  const irrigationQuery = useQuery({
    queryKey: ["irrigation-zones"],
    queryFn: irrigationApi.getZones,
  });

  const latestSensor = sensorsQuery.data?.[0];
  const weatherFarm = farmsQuery.data?.find(
    (farm) => farm.latitude !== null && farm.longitude !== null
  );
  const weatherQuery = useQuery({
    queryKey: ["dashboard-weather", weatherFarm?.id],
    queryFn: () => weatherApi.getCurrent(
      weatherFarm!.latitude!,
      weatherFarm!.longitude!
    ),
    enabled: Boolean(weatherFarm),
    staleTime: 5 * 60_000,
  });

  const latestReadingQuery = useQuery({
    queryKey: ["sensor-latest-reading", latestSensor?.id],
    queryFn: () => sensorApi.getLatestReading(latestSensor!.id),
    enabled: !!latestSensor?.id,
  });

  const isLoading =
    farmsQuery.isLoading ||
    cropsQuery.isLoading ||
    cropPlantingsQuery.isLoading ||
    sensorsQuery.isLoading ||
    irrigationQuery.isLoading ||
    weatherQuery.isLoading ||
    latestReadingQuery.isLoading;

  const isError =
    farmsQuery.isError ||
    cropsQuery.isError ||
    cropPlantingsQuery.isError ||
    sensorsQuery.isError ||
    irrigationQuery.isError ||
    weatherQuery.isError ||
    latestReadingQuery.isError;

  const error =
    farmsQuery.error ||
    cropsQuery.error ||
    cropPlantingsQuery.error ||
    sensorsQuery.error ||
    irrigationQuery.error ||
    weatherQuery.error ||
    latestReadingQuery.error;

  return {
    farms: farmsQuery.data || [],
    crops: cropsQuery.data || [],
    cropPlantings: cropPlantingsQuery.data || [],
    sensors: sensorsQuery.data || [],
    zones: irrigationQuery.data || [],
    latestReading: latestReadingQuery.data || null,
    currentWeather: weatherQuery.data || null,
    weatherFarmName: weatherFarm?.name ?? null,
    isLoading,
    isError,
    error,
  };
};