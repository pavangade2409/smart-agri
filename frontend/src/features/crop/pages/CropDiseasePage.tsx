import { useState } from "react";
import type { FormEvent } from "react";
import { useMutation } from "@tanstack/react-query";
import { ErrorMessage } from "../../../components/common/ErrorMessage";
import { LoadingSpinner } from "../../../components/common/LoadingSpinner";
import { getApiErrorMessage } from "../../../api/apiError";
import { cropDiseaseApi } from "../api/cropDiseaseApi";
import "./crops.css";

export function CropDiseasePage() {
  const [image, setImage] = useState<File>();
  const [crop, setCrop] = useState("cotton");
  const [growthStage, setGrowthStage] = useState("");
  const [language, setLanguage] = useState<"en" | "te">("en");
  const [question, setQuestion] = useState("");
  const mutation = useMutation({ mutationFn: cropDiseaseApi.analyze });

  function submit(event: FormEvent) {
    event.preventDefault();
    if (!image) return;
    mutation.mutate({ image, crop, growthStage: growthStage || undefined, language, question: question || undefined });
  }

  return (
    <section className="crops-page">
      <header className="crops-page__header"><div><p className="crops-page__eyebrow">Crop diagnosis</p><h2>Crop Disease Detection</h2><p>Upload a clear leaf photo for a preliminary AI assessment.</p></div></header>
      <form className="crops-toolbar" onSubmit={submit}>
        <label>Crop<select value={crop} onChange={(event) => setCrop(event.target.value)}><option value="cotton">Cotton</option><option value="chilli">Chilli</option><option value="maize">Maize</option><option value="rice">Rice</option><option value="other">Other crop</option></select></label>
        <label>Growth stage<input value={growthStage} onChange={(event) => setGrowthStage(event.target.value)} placeholder="Vegetative, flowering..." /></label>
        <label>Language<select value={language} onChange={(event) => setLanguage(event.target.value as "en" | "te")}><option value="en">English</option><option value="te">తెలుగు</option></select></label>
        <label>Leaf photo<input type="file" accept="image/jpeg,image/png,image/webp" onChange={(event) => setImage(event.target.files?.[0])} /></label>
        <label>Your question<textarea value={question} onChange={(event) => setQuestion(event.target.value)} placeholder="What are the yellow spots on this leaf?" /></label>
        <button type="submit" disabled={!image || mutation.isPending}>Analyze crop image</button>
      </form>
      {mutation.isPending && <LoadingSpinner />}
      {mutation.isError && <ErrorMessage message={getApiErrorMessage(mutation.error)} />}
      {mutation.data && <article className="crops-loading-card"><h3>Diagnosis: {mutation.data.analysis?.detectedIssue ?? "Review required"}</h3>{mutation.data.analysis?.confidence !== undefined && <p>Confidence: {mutation.data.analysis.confidence}</p>}<p>{mutation.data.answer}</p><small>AI diagnosis is preliminary. Confirm with a local agricultural officer before treatment.</small></article>}
    </section>
  );
}
