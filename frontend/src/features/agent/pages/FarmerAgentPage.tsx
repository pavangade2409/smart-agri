import { useState } from "react";
import type { FormEvent } from "react";
import { useMutation } from "@tanstack/react-query";
import { getApiErrorMessage } from "../../../api/apiError";
import { ErrorMessage } from "../../../components/common/ErrorMessage";
import { LoadingSpinner } from "../../../components/common/LoadingSpinner";
import { useFarms } from "../../farm/hooks/useFarms";
import { agentApi } from "../api/agentApi";
import type { AgentResponse } from "../api/agentApi";
import "./farmerAgent.css";

export function FarmerAgentPage() {
  const farmsQuery = useFarms();
  const [farmId, setFarmId] = useState("");
  const [message, setMessage] = useState("");
  const [conversationId, setConversationId] = useState<string>();
  const [language, setLanguage] = useState<"en" | "te">("en");
  const [messages, setMessages] = useState<Array<{
    role: "user" | "agent";
    text: string;
    response?: AgentResponse;
  }>>([]);
  const mutation = useMutation({
    mutationFn: agentApi.ask,
    onSuccess: (response, request) => {
      setConversationId(response.conversationId);
      setMessages((current) => [
        ...current,
        { role: "user", text: request.message },
        { role: "agent", text: response.answer, response },
      ]);
      setMessage("");
    },
  });

  function startVoiceInput() {
    const speechWindow = window as Window & {
      SpeechRecognition?: new () => {
        lang: string;
        onresult: (event: { results: ArrayLike<ArrayLike<{ transcript: string }>> }) => void;
        start: () => void;
      };
      webkitSpeechRecognition?: new () => {
        lang: string;
        onresult: (event: { results: ArrayLike<ArrayLike<{ transcript: string }>> }) => void;
        start: () => void;
      };
    };
    const Recognition = speechWindow.SpeechRecognition ?? speechWindow.webkitSpeechRecognition;
    if (!Recognition) return;
    const recognition = new Recognition();
    recognition.lang = language === "te" ? "te-IN" : "en-IN";
    recognition.onresult = (event) => {
      const transcript = event.results[0]?.[0]?.transcript;
      if (transcript) setMessage(transcript);
    };
    recognition.start();
  }

  function submit(event: FormEvent) {
    event.preventDefault();
    const trimmedMessage = message.trim();
    if (!trimmedMessage) return;
    const parsedFarmId = Number(farmId);
    mutation.mutate({
      ...(Number.isInteger(parsedFarmId) && parsedFarmId > 0 ? { farmId: parsedFarmId } : {}),
      conversationId,
      message: trimmedMessage,
      language,
    });
  }

  function askSuggestion(question: string) {
    setMessage(question);
  }

  return (
    <section className="farmer-agent-page">
      <header className="farmer-agent-header">
        <div>
          <p className="farmer-agent-eyebrow">AI farm advisor</p>
          <h2>Farmer Agent</h2>
          <p>Ask about crop problems and get advice informed by your farm data and online sources.</p>
        </div>
        <span className="agent-status">● Ready</span>
      </header>

      <form className="agent-context" onSubmit={submit}>
        <label>
          Farm
          <select value={farmId} onChange={(event) => setFarmId(event.target.value)}>
            <option value="">General question (no farm)</option>
            {farmsQuery.data?.map((farm) => (
              <option key={farm.id} value={farm.id}>{farm.name}</option>
            ))}
          </select>
        </label>
        <label>
          Response language
          <select value={language} onChange={(event) => setLanguage(event.target.value as "en" | "te")}>
            <option value="en">English</option>
            <option value="te">తెలుగు (Telugu)</option>
          </select>
        </label>
      </form>

      <div className="agent-conversation" aria-live="polite">
        {!messages.length && !mutation.isPending && (
          <>
            <p className="agent-empty">Ask about crop growth, pests, chemicals, irrigation, soil, or weather. Select a farm for farm-specific analysis.</p>
            <div className="agent-suggestions">
              <button type="button" onClick={() => askSuggestion("Should I irrigate today?")}>Irrigation advice</button>
              <button type="button" onClick={() => askSuggestion("Which fertilizer is suitable for my crop?")}>Crop nutrition</button>
              <button type="button" onClick={() => askSuggestion("How can I identify crop pests or diseases?")}>Pest and disease</button>
              <button type="button" onClick={() => askSuggestion("What is the best time to harvest wheat?")}>Harvest guidance</button>
            </div>
          </>
        )}
        {farmsQuery.isLoading && <LoadingSpinner />}
        {farmsQuery.isError && <ErrorMessage message={getApiErrorMessage(farmsQuery.error)} />}
        {mutation.isPending && <LoadingSpinner />}
        {mutation.isError && <ErrorMessage message={getApiErrorMessage(mutation.error)} />}
        {messages.map((item, index) => (
          <article key={`${item.role}-${index}`} className={item.role === "user" ? "agent-question" : "agent-answer"}>
            <span>{item.role === "user" ? "You" : "Agent response"}</span>
            <p>{item.text}</p>
            {item.role === "agent" && item.response && (
              <div className="agent-web-sources">
                <strong>
                  {item.response.webResearchAvailable
                    ? "Web research checked"
                    : "Live web research unavailable"}
                </strong>
                {(item.response.webSources ?? []).map((source) => (
                  <a
                    key={source.url}
                    href={source.url}
                    target="_blank"
                    rel="noreferrer"
                  >
                    {source.title}
                    {source.publishedDate ? ` (${source.publishedDate})` : ""}
                  </a>
                ))}
                {item.response.webResearchAvailable && !item.response.webSources?.length && (
                  <small>No reliable web sources were found for this question.</small>
                )}
              </div>
            )}
          </article>
        ))}
      </div>

      <form className="agent-composer" onSubmit={submit}>
        <label htmlFor="agent-message">Your question</label>
        <textarea id="agent-message" value={message} onChange={(event) => setMessage(event.target.value)} placeholder="Ask about irrigation, crop health, sensors, or weather..." rows={4} />
        <small className="agent-privacy-note">
          When web research is enabled, your question is searched online after email addresses and phone numbers are removed. Do not include passwords or private account details.
        </small>
        <div className="agent-composer-actions">
          <button type="button" onClick={startVoiceInput}>🎤 Speak</button>
          <button type="submit" disabled={mutation.isPending || !message.trim() || farmsQuery.isLoading}>Ask Farmer Agent</button>
        </div>
      </form>
    </section>
  );
}
