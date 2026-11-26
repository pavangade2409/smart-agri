import { useMemo, useState } from "react";
import type { FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { getApiErrorMessage } from "../../../api/apiError";
import { ErrorMessage } from "../../../components/common/ErrorMessage";
import { LoadingSpinner } from "../../../components/common/LoadingSpinner";
import type { Plot } from "../../farm/api/farmApi";
import { farmApi } from "../../farm/api/farmApi";
import { useFarms } from "../../farm/hooks/useFarms";
import { cropApi } from "../../crop/api/cropApi";
import type { Crop, CropPlanting } from "../../../types/crop";
import { soilHealthApi } from "../api/soilHealthApi";
import type {
  CreateNpkMeasurement,
  NpkMeasurement,
  SoilCropGrowthStage,
  SoilMeasurementFilters,
  SoilSamplingStage,
  SoilTestingSeason,
} from "../api/soilHealthApi";
import "./soil-health.css";

type ComparisonMetric = "nitrogen" | "phosphorus" | "potassium" | "phValue" | "ecValue";

const growthStages: SoilCropGrowthStage[] = [
  "PLANNED", "SEEDING", "GERMINATION", "VEGETATIVE",
  "FLOWERING", "FRUITING", "MATURING", "HARVESTED",
];
const samplingStages: SoilSamplingStage[] = [
  "PRE_SOWING", "DURING_CROP_GROWTH", "POST_HARVEST",
];
const seasons: SoilTestingSeason[] = ["KHARIF", "RABI", "ZAID", "OTHER"];
const metrics: { id: ComparisonMetric; label: string }[] = [
  { id: "nitrogen", label: "Nitrogen (N)" },
  { id: "phosphorus", label: "Phosphorus (P)" },
  { id: "potassium", label: "Potassium (K)" },
  { id: "phValue", label: "pH" },
  { id: "ecValue", label: "Electrical conductivity (EC)" },
];

function localDateTimeValue() {
  const date = new Date();
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 16);
}

function cropLabel(planting: CropPlanting) {
  return `${planting.cropName}${planting.variety ? ` — ${planting.variety}` : ""}`;
}

function seasonLabel(season: string) {
  return season.charAt(0) + season.slice(1).toLowerCase();
}

function plotName(plotId: number | null, plots: Plot[]) {
  if (plotId === null) return "Farm-level sample";
  return plots.find((plot) => plot.plotId === plotId)?.plotName ?? `Field ${plotId}`;
}

function metricValue(measurement: NpkMeasurement, metric: ComparisonMetric) {
  return measurement[metric];
}

function metricUnit(measurement: NpkMeasurement, metric: ComparisonMetric) {
  if (metric === "phValue") return "pH";
  if (metric === "ecValue") return measurement.ecUnit;
  return measurement.unit;
}

function comparisonKey(unit: string, method: string) {
  return `${unit.toLocaleLowerCase()}|||${method.trim().toLocaleLowerCase()}`;
}

function recommendationFor(
  measurement: NpkMeasurement,
  planting: CropPlanting | undefined,
  crop: Crop | undefined,
) {
  const recordedNpk = `Recorded N/P/K: ${measurement.nitrogen}/${measurement.phosphorus}/${measurement.potassium} ${measurement.unit}.`;
  if (!planting || !crop) {
    return `${recordedNpk} This test is not linked to a crop record, so a crop-specific recommendation cannot be made.`;
  }
  const stage = measurement.cropGrowthStage?.replaceAll("_", " ").toLowerCase()
    ?? "not recorded";
  const testDate = new Date(measurement.testDate).toLocaleDateString();
  const hasPhTargets = crop.minPh !== null && crop.minPh !== undefined
    && crop.maxPh !== null && crop.maxPh !== undefined;
  if (measurement.phValue === null || !hasPhTargets) {
    return `${recordedNpk} ${crop.name} was at ${stage} when sampled on ${testDate}. The crop catalog does not provide complete pH targets, or this test has no pH result. Nutrient target ranges are not configured, so no N/P/K deficiency or fertilizer dose is inferred.`;
  }
  if (measurement.phValue < crop.minPh!) {
    return `${recordedNpk} For ${crop.name} at ${stage}, recorded pH ${measurement.phValue} is below its catalog range (${crop.minPh}–${crop.maxPh}). Confirm the test method and discuss a suitable correction with a local agronomist before applying amendments. N/P/K targets are unavailable, so this is not a nutrient-deficiency diagnosis.`;
  }
  if (measurement.phValue > crop.maxPh!) {
    return `${recordedNpk} For ${crop.name} at ${stage}, recorded pH ${measurement.phValue} is above its catalog range (${crop.minPh}–${crop.maxPh}). Confirm the test method and discuss a suitable correction with a local agronomist before applying amendments. N/P/K targets are unavailable, so this is not a nutrient-deficiency diagnosis.`;
  }
  return `${recordedNpk} For ${crop.name} at ${stage}, recorded pH ${measurement.phValue} falls within its catalog range (${crop.minPh}–${crop.maxPh}). Continue crop-stage monitoring; this does not establish that N/P/K levels are adequate because crop nutrient targets are not configured.`;
}

export function SoilHealthPage() {
  const farmsQuery = useFarms();
  const plantingsQuery = useQuery({
    queryKey: ["crop-plantings"],
    queryFn: cropApi.getMyPlantings,
  });
  const cropsQuery = useQuery({ queryKey: ["crops"], queryFn: cropApi.getAll });
  const farms = useMemo(() => farmsQuery.data ?? [], [farmsQuery.data]);
  const plantings = useMemo(() => plantingsQuery.data ?? [], [plantingsQuery.data]);
  const crops = useMemo(() => cropsQuery.data ?? [], [cropsQuery.data]);

  const [filterFarmId, setFilterFarmId] = useState("");
  const [filterPlotId, setFilterPlotId] = useState("");
  const [filterCropPlantingId, setFilterCropPlantingId] = useState("");
  const [filterSeason, setFilterSeason] = useState("");
  const [filterCropYear, setFilterCropYear] = useState("");
  const [filterFromDate, setFilterFromDate] = useState("");
  const [filterToDate, setFilterToDate] = useState("");

  const [formFarmId, setFormFarmId] = useState("");
  const [formPlotId, setFormPlotId] = useState("");
  const [cropPlantingId, setCropPlantingId] = useState("");
  const [season, setSeason] = useState<SoilTestingSeason>("KHARIF");
  const [cropYear, setCropYear] = useState(String(new Date().getFullYear()));
  const [cropGrowthStage, setCropGrowthStage] = useState<SoilCropGrowthStage>("PLANNED");
  const [samplingStage, setSamplingStage] = useState<SoilSamplingStage>("PRE_SOWING");
  const [nitrogen, setNitrogen] = useState("");
  const [phosphorus, setPhosphorus] = useState("");
  const [potassium, setPotassium] = useState("");
  const [phValue, setPhValue] = useState("");
  const [ecValue, setEcValue] = useState("");
  const [ecUnit, setEcUnit] = useState("dS/m");
  const [unit, setUnit] = useState("mg/kg");
  const [testingMethod, setTestingMethod] = useState("");
  const [testDate, setTestDate] = useState(localDateTimeValue);
  const [source, setSource] = useState<"FARMER_ENTRY" | "LAB_ANALYSIS">("FARMER_ENTRY");
  const [formError, setFormError] = useState("");
  const [comparisonMetric, setComparisonMetric] = useState<ComparisonMetric>("nitrogen");
  const [comparisonGroup, setComparisonGroup] = useState("");
  const queryClient = useQueryClient();

  const formFarm = farms.find((farm) => String(farm.id) === (formFarmId || farms[0]?.id));
  const selectedFormFarmId = Number(formFarm?.id ?? 0);
  const selectedFilterFarmId = filterFarmId ? Number(filterFarmId) : undefined;
  const formPlotsQuery = useQuery({
    queryKey: ["plots", selectedFormFarmId],
    queryFn: () => farmApi.getPlots(selectedFormFarmId),
    enabled: selectedFormFarmId > 0,
  });
  const filterPlotsQuery = useQuery({
    queryKey: ["plots", selectedFilterFarmId],
    queryFn: () => farmApi.getPlots(selectedFilterFarmId!),
    enabled: selectedFilterFarmId !== undefined,
  });
  const filteredPlantings = plantings.filter((planting) =>
    !selectedFilterFarmId || planting.farmId === selectedFilterFarmId
  );
  const filters: SoilMeasurementFilters = {
    farmId: selectedFilterFarmId,
    plotId: filterPlotId ? Number(filterPlotId) : undefined,
    cropPlantingId: filterCropPlantingId || undefined,
    season: (seasons as string[]).includes(filterSeason)
      ? filterSeason as SoilTestingSeason
      : undefined,
    cropYear: filterCropYear ? Number(filterCropYear) : undefined,
    fromDate: filterFromDate || undefined,
    toDate: filterToDate || undefined,
  };
  const measurementsQuery = useQuery({
    queryKey: ["soil-health", "npk", filters],
    queryFn: () => soilHealthApi.getForFarm(filters),
    enabled: farmsQuery.isSuccess,
  });
  const createMutation = useMutation({
    mutationFn: soilHealthApi.createMeasurement,
    onSuccess: async () => {
      setNitrogen("");
      setPhosphorus("");
      setPotassium("");
      setPhValue("");
      setEcValue("");
      setTestDate(localDateTimeValue());
      setFormError("");
      await queryClient.invalidateQueries({ queryKey: ["soil-health", "npk"] });
    },
    onError: (error) => setFormError(getApiErrorMessage(error)),
  });

  const measurements = useMemo(
    () => measurementsQuery.data ?? [],
    [measurementsQuery.data]
  );
  const comparisons = useMemo(() => {
    const groups = new Map<string, { key: string; label: string; rows: NpkMeasurement[] }>();
    for (const measurement of measurements) {
      const value = metricValue(measurement, comparisonMetric);
      const unitName = metricUnit(measurement, comparisonMetric);
      const method = measurement.testingMethod?.trim();
      if (value === null || value === undefined || !unitName || !method) continue;
      const key = comparisonKey(unitName, method);
      const farmName = farms.find((farm) => Number(farm.id) === measurement.farmId)?.name
        ?? `Farm ${measurement.farmId}`;
      const linkedPlanting = plantings.find((planting) => planting.id === measurement.cropPlantingId);
      const cropKey = linkedPlanting
        ? `${linkedPlanting.cropId}:${linkedPlanting.variety ?? ""}`
        : "uncropped";
      const locationKey = `${measurement.farmId}|${measurement.plotId ?? "farm"}|${cropKey}`;
      const groupKey = `${locationKey}|||${key}`;
      const locationLabel = `${farmName} · ${measurement.plotId === null
        ? "Farm-level"
        : (filterPlotsQuery.data ?? formPlotsQuery.data ?? [])
          .find((plot) => plot.plotId === measurement.plotId)?.plotName ?? `Field ${measurement.plotId}`
      }${linkedPlanting ? ` · ${linkedPlanting.cropName}` : ""}`;
      const group = groups.get(groupKey) ?? {
        key: groupKey,
        label: `${locationLabel} · ${unitName} · ${method}`,
        rows: [],
      };
      group.rows.push(measurement);
      groups.set(groupKey, group);
    }
    return [...groups.values()];
  }, [measurements, comparisonMetric, farms, plantings, filterPlotsQuery.data, formPlotsQuery.data]);
  const currentComparison = comparisons.find((group) => group.key === comparisonGroup)
    ?? comparisons[0];
  const latestMeasurement = measurements[0];
  const latestPlanting = latestMeasurement?.cropPlantingId
    ? plantings.find((planting) => planting.id === latestMeasurement.cropPlantingId)
    : undefined;
  const latestCrop = latestPlanting
    ? crops.find((crop) => crop.id === latestPlanting.cropId)
    : undefined;

  function submitMeasurement(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const requiredNumbers = [nitrogen, phosphorus, potassium];
    const values = requiredNumbers.map(Number);
    const optionalPh = phValue.trim() ? Number(phValue) : undefined;
    const optionalEc = ecValue.trim() ? Number(ecValue) : undefined;
    if (!selectedFormFarmId || values.some((value, index) =>
      !requiredNumbers[index].trim() || !Number.isFinite(value) || value < 0
    )) {
      setFormError("Choose a farm and enter valid, non-negative N, P, and K values.");
      return;
    }
    if ((optionalPh !== undefined && (!Number.isFinite(optionalPh) || optionalPh < 0 || optionalPh > 14))
      || (optionalEc !== undefined && (!Number.isFinite(optionalEc) || optionalEc < 0))) {
      setFormError("Enter pH between 0 and 14 and a non-negative EC value.");
      return;
    }
    if (optionalEc !== undefined && !ecUnit.trim()) {
      setFormError("Select an EC unit when entering an EC result.");
      return;
    }
    if (!testingMethod.trim()) {
      setFormError("Enter the soil testing method so future comparisons can be qualified.");
      return;
    }
    const parsedDate = new Date(testDate);
    const parsedYear = Number(cropYear);
    if (!testDate || Number.isNaN(parsedDate.getTime())
      || parsedDate.getTime() > Date.now() + 5 * 60_000
      || !Number.isInteger(parsedYear) || parsedYear < 1900 || parsedYear > 2200) {
      setFormError("Enter a valid crop year and test date that is not in the future.");
      return;
    }

    const request: CreateNpkMeasurement = {
      farmId: selectedFormFarmId,
      plotId: formPlotId ? Number(formPlotId) : undefined,
      cropPlantingId: cropPlantingId || undefined,
      season,
      cropYear: parsedYear,
      cropGrowthStage,
      samplingStage,
      nitrogen: values[0],
      phosphorus: values[1],
      potassium: values[2],
      phValue: optionalPh,
      ecValue: optionalEc,
      ecUnit: optionalEc === undefined ? undefined : ecUnit,
      testingMethod: testingMethod.trim(),
      unit,
      testDate: parsedDate.toISOString(),
      source,
    };
    createMutation.mutate(request);
  }

  if (farmsQuery.isLoading) return <LoadingSpinner />;
  if (farmsQuery.isError) {
    return <ErrorMessage message={getApiErrorMessage(farmsQuery.error)} />;
  }

  return (
    <section className="soil-health-page">
      <header className="soil-health-page__header">
        <div>
          <p className="soil-health-page__eyebrow">Soil nutrient records</p>
          <h2>Soil Testing &amp; NPK Records</h2>
          <p>Keep dated field tests by agricultural season and crop year. Historical values remain tied to their test details.</p>
        </div>
      </header>

      {farms.length === 0 ? (
        <div className="soil-health-empty">
          <h3>Add a farm to begin</h3>
          <p>Soil test records are associated with one of your saved farms.</p>
        </div>
      ) : (
        <>
          {plantingsQuery.isError && <ErrorMessage message={`Crop associations could not be loaded: ${getApiErrorMessage(plantingsQuery.error)}`} />}
          {cropsQuery.isError && <ErrorMessage message={`Crop requirements could not be loaded: ${getApiErrorMessage(cropsQuery.error)}`} />}
          <form className="npk-form" onSubmit={submitMeasurement}>
            <h3 className="npk-form__title">Record a soil test</h3>
            <label>Farm
              <select value={String(selectedFormFarmId)} onChange={(event) => {
                setFormFarmId(event.target.value);
                setFormPlotId("");
                setCropPlantingId("");
              }}>
                {farms.map((farm) => <option key={farm.id} value={farm.id}>{farm.name}</option>)}
              </select>
            </label>
            <label>Field
              <select value={formPlotId} onChange={(event) => setFormPlotId(event.target.value)}>
                <option value="">Farm-level sample</option>
                {(formPlotsQuery.data ?? []).map((plot) => (
                  <option key={plot.plotId} value={plot.plotId}>{plot.plotName}</option>
                ))}
              </select>
            </label>
            {formPlotsQuery.isError && <p className="npk-form__error">Could not load fields: {getApiErrorMessage(formPlotsQuery.error)}</p>}
            <label>Crop record (optional)
              <select value={cropPlantingId} onChange={(event) => setCropPlantingId(event.target.value)}>
                <option value="">No crop association</option>
                {plantings.filter((planting) => planting.farmId === selectedFormFarmId && !planting.archived)
                  .map((planting) => <option key={planting.id} value={planting.id}>{cropLabel(planting)}</option>)}
              </select>
            </label>
            <label>Season
              <select value={season} onChange={(event) => {
                const value = event.target.value;
                if ((seasons as string[]).includes(value)) setSeason(value as SoilTestingSeason);
              }}>
                {seasons.map((value) => <option key={value} value={value}>{seasonLabel(value)}</option>)}
              </select>
            </label>
            <label>Crop year
              <input type="number" min="1900" max="2200" value={cropYear}
                onChange={(event) => setCropYear(event.target.value)} required />
            </label>
            <label>Crop growth stage at sampling
              <select value={cropGrowthStage} onChange={(event) => {
                const value = event.target.value;
                if ((growthStages as string[]).includes(value)) setCropGrowthStage(value as SoilCropGrowthStage);
              }}>
                {growthStages.map((value) => <option key={value} value={value}>{value.replaceAll("_", " ")}</option>)}
              </select>
            </label>
            <label>Sampling stage
              <select value={samplingStage} onChange={(event) => {
                const value = event.target.value;
                if ((samplingStages as string[]).includes(value)) setSamplingStage(value as SoilSamplingStage);
              }}>
                {samplingStages.map((value) => <option key={value} value={value}>{value.replaceAll("_", " ").toLowerCase()}</option>)}
              </select>
            </label>
            <label>Test date
              <input type="datetime-local" value={testDate}
                onChange={(event) => setTestDate(event.target.value)} required />
            </label>
            <label>Nitrogen (N)
              <input type="number" min="0" step="any" value={nitrogen}
                onChange={(event) => setNitrogen(event.target.value)} required />
            </label>
            <label>Phosphorus (P)
              <input type="number" min="0" step="any" value={phosphorus}
                onChange={(event) => setPhosphorus(event.target.value)} required />
            </label>
            <label>Potassium (K)
              <input type="number" min="0" step="any" value={potassium}
                onChange={(event) => setPotassium(event.target.value)} required />
            </label>
            <label>NPK unit
              <select value={unit} onChange={(event) => setUnit(event.target.value)}>
                <option value="mg/kg">mg/kg</option><option value="ppm">ppm</option><option value="kg/ha">kg/ha</option>
              </select>
            </label>
            <label>pH (optional)
              <input type="number" min="0" max="14" step="any" value={phValue}
                onChange={(event) => setPhValue(event.target.value)} />
            </label>
            <label>EC (optional)
              <input type="number" min="0" step="any" value={ecValue}
                onChange={(event) => setEcValue(event.target.value)} />
            </label>
            <label>EC unit
              <select value={ecUnit} onChange={(event) => setEcUnit(event.target.value)}>
                <option value="dS/m">dS/m</option><option value="mS/cm">mS/cm</option><option value="µS/cm">µS/cm</option>
              </select>
            </label>
            <label>Testing method
              <input value={testingMethod} maxLength={100} placeholder="e.g. lab extraction method"
                onChange={(event) => setTestingMethod(event.target.value)} required />
            </label>
            <label>Measurement source
              <select value={source} onChange={(event) => setSource(
                event.target.value === "LAB_ANALYSIS" ? "LAB_ANALYSIS" : "FARMER_ENTRY"
              )}>
                <option value="FARMER_ENTRY">Farmer-entered result</option>
                <option value="LAB_ANALYSIS">Laboratory analysis</option>
              </select>
            </label>
            {formError && <p className="npk-form__error" role="alert">{formError}</p>}
            <p className="npk-form__note">Enter results from an actual soil test. Sensor ingestion is not configured; no mock readings are generated.</p>
            <button type="submit" disabled={createMutation.isPending}>
              {createMutation.isPending ? "Saving…" : "Save soil test"}
            </button>
          </form>

          <section className="npk-filters" aria-label="Filter soil tests">
            <h3>Filter tests</h3>
            <label>Farm
              <select value={filterFarmId} onChange={(event) => {
                setFilterFarmId(event.target.value);
                setFilterPlotId("");
                setFilterCropPlantingId("");
              }}>
                <option value="">All farms</option>
                {farms.map((farm) => <option key={farm.id} value={farm.id}>{farm.name}</option>)}
              </select>
            </label>
            <label>Field
              <select value={filterPlotId} onChange={(event) => setFilterPlotId(event.target.value)}
                disabled={!selectedFilterFarmId}>
                <option value="">All fields</option>
                {(filterPlotsQuery.data ?? []).map((plot) => (
                  <option key={plot.plotId} value={plot.plotId}>{plot.plotName}</option>
                ))}
              </select>
            </label>
            <label>Crop
              <select value={filterCropPlantingId} onChange={(event) => setFilterCropPlantingId(event.target.value)}>
                <option value="">All crops</option>
                {filteredPlantings.map((planting) => (
                  <option key={planting.id} value={planting.id}>{cropLabel(planting)}</option>
                ))}
              </select>
            </label>
            <label>Season
              <select value={filterSeason} onChange={(event) => setFilterSeason(event.target.value)}>
                <option value="">All seasons</option>
                {seasons.map((value) => <option key={value} value={value}>{seasonLabel(value)}</option>)}
              </select>
            </label>
            <label>Crop year
              <input type="number" min="1900" max="2200" value={filterCropYear}
                onChange={(event) => setFilterCropYear(event.target.value)} />
            </label>
            <label>Test date from
              <input type="date" value={filterFromDate} onChange={(event) => setFilterFromDate(event.target.value)} />
            </label>
            <label>Test date to
              <input type="date" value={filterToDate} onChange={(event) => setFilterToDate(event.target.value)} />
            </label>
          </section>

          <section className="npk-history" aria-labelledby="npk-history-title">
            <div className="npk-history__heading">
              <div><p className="soil-health-page__eyebrow">Saved measurements</p><h3 id="npk-history-title">Soil test history</h3></div>
              <span>{measurements.length} records</span>
            </div>
            {measurementsQuery.isLoading && <LoadingSpinner />}
            {measurementsQuery.isError && <ErrorMessage message={getApiErrorMessage(measurementsQuery.error)} />}
            {!measurementsQuery.isLoading && measurements.length === 0 && (
              <div className="soil-health-empty"><p>No tests match these filters. Existing historical tests are not carried forward as current results.</p></div>
            )}
            {latestMeasurement && (
              <article className="npk-latest">
                <div>
                  <p className="soil-health-page__eyebrow">Latest test in this filter</p>
                  <h3>{latestMeasurement.testDate ? new Date(latestMeasurement.testDate).toLocaleString() : "Test date unavailable"}</h3>
                  <p>{latestMeasurement.season ? seasonLabel(latestMeasurement.season) : "Season not recorded"} {latestMeasurement.cropYear ?? ""} · {plotName(latestMeasurement.plotId, filterPlotsQuery.data ?? formPlotsQuery.data ?? [])}</p>
                  <span className="npk-card__source">{latestMeasurement.source.replaceAll("_", " ")}</span>
                  <span className="npk-card__source">{latestMeasurement.testingMethod ?? "Method not recorded"}</span>
                  <p>This is the latest saved test in the selected filters, not an assumed current soil condition.</p>
                </div>
                {latestPlanting && <p>{latestPlanting.cropName} · stage at test: {latestMeasurement.cropGrowthStage?.replaceAll("_", " ") ?? "not recorded"}</p>}
              </article>
            )}
            {!!measurements.length && (
              <div className="npk-history__grid">
                {measurements.map((measurement) => (
                  <article className="npk-card" key={measurement.id}>
                    <div className="npk-card__metadata">
                      <strong>{measurement.season ? seasonLabel(measurement.season) : "Season not recorded"} {measurement.cropYear ?? ""}</strong>
                      <span>{measurement.testDate ? new Date(measurement.testDate).toLocaleString() : "Test date unavailable"}</span>
                      <span>{plotName(measurement.plotId, filterPlotsQuery.data ?? formPlotsQuery.data ?? [])}</span>
                      <span>{measurement.samplingStage?.replaceAll("_", " ").toLowerCase() ?? "Sampling stage not recorded"}</span>
                      <span>{measurement.source.replaceAll("_", " ")} · {measurement.testingMethod ?? "method not recorded"}</span>
                    </div>
                    <div className="npk-card__nutrients">
                      <div><span>Nitrogen</span><strong>{measurement.nitrogen} <small>{measurement.unit}</small></strong></div>
                      <div><span>Phosphorus</span><strong>{measurement.phosphorus} <small>{measurement.unit}</small></strong></div>
                      <div><span>Potassium</span><strong>{measurement.potassium} <small>{measurement.unit}</small></strong></div>
                      <div><span>pH</span><strong>{measurement.phValue ?? "Not measured"}</strong></div>
                      <div><span>EC</span><strong>{measurement.ecValue === null ? "Not measured" : `${measurement.ecValue} ${measurement.ecUnit ?? ""}`}</strong></div>
                    </div>
                  </article>
                ))}
              </div>
            )}
          </section>

          <section className="npk-comparison" aria-labelledby="npk-comparison-title">
            <div className="npk-history__heading">
              <div><p className="soil-health-page__eyebrow">Qualified comparison</p><h3 id="npk-comparison-title">Compare tests and seasons</h3></div>
            </div>
            <div className="npk-comparison__filters">
              <label>Measurement
                <select value={comparisonMetric} onChange={(event) => {
                  const value = event.target.value;
                  if (metrics.some((metric) => metric.id === value)) setComparisonMetric(value as ComparisonMetric);
                  setComparisonGroup("");
                }}>
                  {metrics.map((metric) => <option key={metric.id} value={metric.id}>{metric.label}</option>)}
                </select>
              </label>
              <label>Comparable unit &amp; method
                <select value={currentComparison?.key ?? ""} onChange={(event) => setComparisonGroup(event.target.value)}>
                  {!comparisons.length && <option value="">No comparable test results</option>}
                  {comparisons.map((group) => <option key={group.key} value={group.key}>{group.label}</option>)}
                </select>
              </label>
            </div>
            {!currentComparison ? (
              <p className="npk-form__note">Comparison needs recorded values with matching units and testing methods. Missing methods or values are excluded.</p>
            ) : (
              <div className="npk-comparison__table-wrap">
                <table className="npk-comparison__table">
                  <thead><tr><th>Season / year</th><th>Test date</th><th>Field</th><th>Value</th><th>Crop stage</th><th>Source</th></tr></thead>
                  <tbody>
                    {currentComparison.rows.map((measurement) => (
                      <tr key={measurement.id}>
                        <td>{measurement.season ? seasonLabel(measurement.season) : "—"} {measurement.cropYear ?? ""}</td>
                        <td>{measurement.testDate ? new Date(measurement.testDate).toLocaleDateString() : "—"}</td>
                        <td>{plotName(measurement.plotId, filterPlotsQuery.data ?? formPlotsQuery.data ?? [])}</td>
                        <td>{metricValue(measurement, comparisonMetric)} {metricUnit(measurement, comparisonMetric)}</td>
                        <td>{measurement.cropGrowthStage?.replaceAll("_", " ") ?? "Not recorded"}</td>
                        <td>{measurement.source.replaceAll("_", " ")}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>

          {latestMeasurement && (
            <section className="npk-recommendation" aria-labelledby="npk-recommendation-title">
              <p className="soil-health-page__eyebrow">Evidence-based guidance</p>
              <h3 id="npk-recommendation-title">Crop-specific note</h3>
              <p>{recommendationFor(latestMeasurement, latestPlanting, latestCrop)}</p>
              <p>Assessment is based on the saved test dated {new Date(latestMeasurement.testDate).toLocaleDateString()} from {latestMeasurement.source.replaceAll("_", " ")}. It is not treated as a new/current measurement.</p>
              {latestMeasurement.ecValue !== null && (
                <p>EC result {latestMeasurement.ecValue} {latestMeasurement.ecUnit ?? "(unit not recorded)"} is shown as measured; crop-specific EC tolerance is not configured, so no salinity threshold is inferred.</p>
              )}
            </section>
          )}
        </>
      )}
    </section>
  );
}
