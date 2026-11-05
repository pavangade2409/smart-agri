import { useState } from "react";
import { useMutation, useQuery } from "@tanstack/react-query";
import { getApiErrorMessage } from "../../api/apiError";
import { ErrorMessage } from "../../components/common/ErrorMessage";
import { LoadingSpinner } from "../../components/common/LoadingSpinner";
import { irrigationApi } from "./api/irrigationApi";
import "./irrigation.css";

export function IrrigationPage() {
  const [zoneId, setZoneId] = useState("");
  const [duration, setDuration] = useState(30);
  const zones = useQuery({ queryKey: ["irrigation-zones"], queryFn: irrigationApi.getZones });
  const startMutation = useMutation({ mutationFn: () => irrigationApi.start(zoneId, duration) });

  return (
    <section className="irrigation-page">
      <header className="irrigation-header"><div><p className="irrigation-eyebrow">Water management</p><h2>AI Irrigation Advisor</h2><p>Review zones, estimate runtime, and run controlled irrigation commands.</p></div></header>
      {zones.isLoading && <LoadingSpinner />}
      {zones.isError && <ErrorMessage message={getApiErrorMessage(zones.error)} />}
      {zones.data && <>
        <div className="irrigation-advisor">
          <article><span>Recommended action</span><strong>Check soil moisture first</strong><p>Irrigate only when the root-zone soil is dry and rain is not expected soon.</p></article>
          <article><span>Recommended duration</span><strong>{duration} minutes</strong><p>Adjust duration based on crop stage, soil type, zone size, and water pressure.</p></article>
        </div>
        <form className="irrigation-controls" onSubmit={(event) => { event.preventDefault(); startMutation.mutate(); }}>
          <label>Zone<select value={zoneId} onChange={(event) => setZoneId(event.target.value)} required><option value="">Select an irrigation zone</option>{zones.data.map((zone) => <option key={zone.id} value={zone.id}>{zone.zoneName ?? zone.zoneCode ?? zone.id}</option>)}</select></label>
          <label>Duration (minutes)<input type="number" min="1" max="240" value={duration} onChange={(event) => setDuration(Number(event.target.value))} /></label>
          <button type="submit" disabled={!zoneId || startMutation.isPending}>Start irrigation</button>
        </form>
      </>}
      {startMutation.isError && <ErrorMessage message={getApiErrorMessage(startMutation.error)} />}
      {startMutation.data && <p className="irrigation-result" role="status">{startMutation.data.message}</p>}
    </section>
  );
}
