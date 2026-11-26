import { useMemo, useState } from "react";
import type { FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { getApiErrorMessage } from "../../../api/apiError";
import { ErrorMessage } from "../../../components/common/ErrorMessage";
import { LoadingSpinner } from "../../../components/common/LoadingSpinner";
import StatusBadge from "../../../components/common/StatusBadge";
import type {
  CropGrowthStage,
  CropPlanting,
  CropPlantingUpdateRequest,
} from "../../../types/crop";
import { useFarms } from "../../farm/hooks/useFarms";
import { cropApi } from "../api/cropApi";
import { useCrops } from "../hooks/useCrops";
import "./crops.css";

const growthStages: CropGrowthStage[] = [
  "PLANNED",
  "SEEDING",
  "GERMINATION",
  "VEGETATIVE",
  "FLOWERING",
  "FRUITING",
  "MATURING",
  "HARVESTED",
];

function isGrowthStage(value: string): value is CropGrowthStage {
  return growthStages.some((stage) => stage === value);
}

export function CropsPage() {
  const { data: crops = [], isLoading, isError, error } = useCrops();
  const farmsQuery = useFarms();
  const queryClient = useQueryClient();
  const plantingsQuery = useQuery({
    queryKey: ["crop-plantings"],
    queryFn: cropApi.getMyPlantings,
  });
  const [search, setSearch] = useState("");
  const [farmId, setFarmId] = useState("");
  const [cropId, setCropId] = useState("");
  const [variety, setVariety] = useState("");
  const [area, setArea] = useState("");
  const [sowingDate, setSowingDate] = useState("");
  const [growthStage, setGrowthStage] = useState<CropGrowthStage>("PLANNED");
  const [harvestDate, setHarvestDate] = useState("");
  const [harvestQuantity, setHarvestQuantity] = useState("");
  const [formError, setFormError] = useState("");
  const [editingPlanting, setEditingPlanting] = useState<CropPlanting | null>(null);

  function resetPlantingForm() {
    setEditingPlanting(null);
    setFarmId("");
    setCropId("");
    setVariety("");
    setArea("");
    setSowingDate("");
    setGrowthStage("PLANNED");
    setHarvestDate("");
    setHarvestQuantity("");
    setFormError("");
  }

  const savePlantingMutation = useMutation({
    mutationFn: (request: {
      farmId: number;
      cropId: string;
      variety?: string;
      area: number;
      sowingDate: string;
      growthStage: CropGrowthStage;
      harvestDate?: string;
      harvestQuantity?: number;
    }) => {
      if (editingPlanting) {
        const updateRequest: CropPlantingUpdateRequest = {
          farmId: request.farmId,
          variety: request.variety,
          area: request.area,
          sowingDate: request.sowingDate,
          growthStage: request.growthStage,
          harvestDate: request.harvestDate,
          harvestQuantity: request.harvestQuantity,
        };
        return cropApi.updatePlanting(editingPlanting.id, updateRequest);
      }
      return cropApi.createPlanting(request);
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["crop-plantings"] });
      resetPlantingForm();
    },
    onError: (mutationError) => setFormError(getApiErrorMessage(mutationError)),
  });

  const archivePlantingMutation = useMutation({
    mutationFn: cropApi.archivePlanting,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["crop-plantings"] }),
  });

  function handlePlantingSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const parsedFarmId = Number(farmId);
    const parsedArea = Number(area);
    const parsedHarvestQuantity = harvestQuantity ? Number(harvestQuantity) : undefined;
    if (!Number.isInteger(parsedFarmId) || parsedFarmId <= 0
      || !Number.isFinite(parsedArea) || parsedArea <= 0
      || (parsedHarvestQuantity !== undefined
        && (!Number.isFinite(parsedHarvestQuantity) || parsedHarvestQuantity < 0))) {
      setFormError("Enter a valid farm, area, and harvest quantity.");
      return;
    }

    savePlantingMutation.mutate({
      farmId: parsedFarmId,
      cropId,
      variety: variety.trim() || undefined,
      area: parsedArea,
      sowingDate,
      growthStage,
      harvestDate: harvestDate || undefined,
      harvestQuantity: parsedHarvestQuantity,
    });
  }

  function startEditing(planting: CropPlanting) {
    setEditingPlanting(planting);
    setFarmId(String(planting.farmId));
    setCropId(planting.cropId);
    setVariety(planting.variety ?? "");
    setArea(String(planting.area));
    setSowingDate(planting.sowingDate);
    setGrowthStage(planting.growthStage);
    setHarvestDate(planting.harvestDate ?? "");
    setHarvestQuantity(
      planting.harvestQuantity === null ? "" : String(planting.harvestQuantity)
    );
    setFormError("");
  }

  const visibleCrops = useMemo(() => {
    const term = search.trim().toLowerCase();
    if (!term) return crops;

    return crops.filter((crop) =>
      [crop.name, crop.cropCode, crop.cropType, crop.season]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(term))
    );
  }, [crops, search]);

  if (isLoading) return <LoadingSpinner />;
  if (isError) return <ErrorMessage message={getApiErrorMessage(error)} />;

  return (
    <section className="crops-page">
      <header className="crops-page__header">
        <div>
          <p className="crops-page__eyebrow">Crop catalog</p>
          <h2>Crops</h2>
          <p>Browse the crop varieties available for your farm planning.</p>
        </div>
        <div className="crops-page__count">{crops.length} crops</div>
      </header>

      <label className="crops-search">
        <span className="sr-only">Search crops</span>
        <span aria-hidden="true">⌕</span>
        <input
          type="search"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
          placeholder="Search by name, code, type, or season"
        />
      </label>

      {visibleCrops.length === 0 ? (
        <div className="crops-empty-state">
          <span aria-hidden="true">🌱</span>
          <h3>{crops.length === 0 ? "No crops yet" : "No matching crops"}</h3>
          <p>
            {crops.length === 0
              ? "Create crop records in the backend to populate this catalog."
              : "Try a different search term."}
          </p>
        </div>
      ) : (
        <div className="crops-grid">
          {visibleCrops.map((crop) => (
            <article className="crop-card" key={crop.id}>
              <div className="crop-card__topline">
                <span className="crop-card__code">{crop.cropCode}</span>
                <StatusBadge status={crop.status} />
              </div>
              <h3>{crop.name}</h3>
              <p className="crop-card__scientific">{crop.scientificName ?? "Scientific name not set"}</p>
              <dl className="crop-card__details">
                <div><dt>Type</dt><dd>{crop.cropType}</dd></div>
                <div><dt>Season</dt><dd>{crop.season}</dd></div>
                <div><dt>Duration</dt><dd>{crop.durationDays ? `${crop.durationDays} days` : "-"}</dd></div>
                <div><dt>Water need</dt><dd>{"waterRequirement" in crop ? String(crop.waterRequirement ?? "-") : "-"}</dd></div>
              </dl>
            </article>
          ))}
        </div>
      )}

      <section className="crop-plantings" aria-labelledby="crop-plantings-title">
        <header className="crop-plantings__header">
          <div>
            <p className="crops-page__eyebrow">Farm records</p>
            <h2 id="crop-plantings-title">Crops growing on your farms</h2>
            <p>Track variety, planted area, sowing, growth stage, and harvest for each farm.</p>
          </div>
        </header>

        {farmsQuery.isError && <ErrorMessage message={getApiErrorMessage(farmsQuery.error)} />}
        {plantingsQuery.isError && <ErrorMessage message={getApiErrorMessage(plantingsQuery.error)} />}
        {archivePlantingMutation.isError && (
          <ErrorMessage message={getApiErrorMessage(archivePlantingMutation.error)} />
        )}
        {savePlantingMutation.isError && (
          <ErrorMessage message={getApiErrorMessage(savePlantingMutation.error)} />
        )}

        {farmsQuery.isLoading || plantingsQuery.isLoading ? <LoadingSpinner /> : (
          <>
            <form className="crop-planting-form" onSubmit={handlePlantingSubmit}>
              <label>
                Farm
                <select required value={farmId} onChange={(event) => setFarmId(event.target.value)}>
                  <option value="">Select a farm</option>
                  {farmsQuery.data?.map((farm) => (
                    <option key={farm.id} value={farm.id}>{farm.name}</option>
                  ))}
                </select>
              </label>
              <label>
                Crop
                <select required disabled={Boolean(editingPlanting)} value={cropId} onChange={(event) => setCropId(event.target.value)}>
                  <option value="">Select a crop</option>
                  {crops.filter((crop) => crop.status === "ACTIVE" || crop.id === editingPlanting?.cropId).map((crop) => (
                    <option key={crop.id} value={crop.id}>{crop.name} ({crop.cropCode})</option>
                  ))}
                </select>
              </label>
              <label>
                Variety
                <input maxLength={100} value={variety} onChange={(event) => setVariety(event.target.value)} />
              </label>
              <label>
                Area (acres)
                <input type="number" min="0.01" step="0.01" required value={area} onChange={(event) => setArea(event.target.value)} />
              </label>
              <label>
                Sowing date
                <input type="date" required max={new Date().toISOString().slice(0, 10)} value={sowingDate} onChange={(event) => setSowingDate(event.target.value)} />
              </label>
              <label>
                Growth stage
                <select value={growthStage} onChange={(event) => {
                  if (isGrowthStage(event.target.value)) setGrowthStage(event.target.value);
                }}>
                  {growthStages.map((stage) => <option key={stage} value={stage}>{stage.replaceAll("_", " ")}</option>)}
                </select>
              </label>
              <label>
                Harvest date
                <input type="date" min={sowingDate || undefined} value={harvestDate} onChange={(event) => setHarvestDate(event.target.value)} />
              </label>
              <label>
                Harvest quantity (kg)
                <input type="number" min="0" step="0.01" value={harvestQuantity} onChange={(event) => setHarvestQuantity(event.target.value)} />
              </label>
              {formError && <p className="crop-planting-form__error" role="alert">{formError}</p>}
              <button type="submit" disabled={savePlantingMutation.isPending || !farmsQuery.data?.length || (!editingPlanting && !crops.some((crop) => crop.status === "ACTIVE"))}>
                {savePlantingMutation.isPending ? "Saving..." : editingPlanting ? "Save changes" : "Add farm crop"}
              </button>
              {editingPlanting && (
                <button type="button" onClick={resetPlantingForm} disabled={savePlantingMutation.isPending}>
                  Cancel edit
                </button>
              )}
            </form>

            {farmsQuery.data?.length === 0 && (
              <p className="crop-plantings__empty">Add a farm before creating a farm crop record.</p>
            )}

            {plantingsQuery.data?.length ? (
              <div className="crop-plantings__grid">
                {plantingsQuery.data.map((planting) => {
                  const farm = farmsQuery.data?.find((item) => item.id === String(planting.farmId));
                  return (
                    <article className="crop-planting-card" key={planting.id}>
                      <div className="crop-card__topline">
                        <strong>{planting.cropName}</strong>
                        <span>{planting.growthStage.replaceAll("_", " ")}</span>
                      </div>
                      <p>{farm?.name ?? "Farm unavailable"}{planting.variety ? ` · ${planting.variety}` : ""}</p>
                      <p>{planting.area} acres · Sown {planting.sowingDate}</p>
                      {planting.harvestDate && <p>Harvested {planting.harvestDate}{planting.harvestQuantity !== null ? ` · ${planting.harvestQuantity} kg` : ""}</p>}
                      <button
                        type="button"
                        onClick={() => startEditing(planting)}
                        disabled={archivePlantingMutation.isPending || savePlantingMutation.isPending}
                      >
                        Edit
                      </button>
                      <button
                        type="button"
                        onClick={() => archivePlantingMutation.mutate(planting.id)}
                        disabled={archivePlantingMutation.isPending}
                      >
                        Archive
                      </button>
                    </article>
                  );
                })}
              </div>
            ) : (
              <p className="crop-plantings__empty">No active farm crop records yet.</p>
            )}
          </>
        )}
      </section>
    </section>
  );
}
