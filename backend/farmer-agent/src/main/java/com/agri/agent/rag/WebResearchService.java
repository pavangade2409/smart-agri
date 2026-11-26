package com.agri.agent.rag;

import com.agri.agent.dto.WebSource;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class WebResearchService {
    private static final int MAX_RESULTS = 5;
    private static final int MAX_SNIPPET_CHARS = 1400;
    private static final Pattern EMAIL = Pattern.compile(
            "(?i)\\b[\\w.+-]+@[\\w.-]+\\.[a-z]{2,}\\b"
    );
    private static final Pattern PHONE = Pattern.compile(
            "(?<!\\d)(?:\\+?\\d[\\s().-]*){8,15}(?!\\d)"
    );
    private static final List<String> OFFICIAL_DOMAINS = List.of(
            "ppqs.gov.in",
            "icar.gov.in",
            "icar.org.in",
            "agriwelfare.gov.in",
            "agricoop.gov.in",
            "krishi.icar.gov.in",
            "gov.in",
            "nic.in"
    );

    private final RestClient client;
    private final String apiKey;
    private final String country;

    public WebResearchService(
            RestClient.Builder builder,
            @Value("${tavily.api-key:}") String apiKey,
            @Value("${tavily.base-url:https://api.tavily.com}") String baseUrl,
            @Value("${tavily.country:}") String country
    ) {
        this.client = builder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
        this.country = country;
    }

    public WebResearchResult research(String question, String plan) {
        if (apiKey == null || apiKey.isBlank()) {
            return WebResearchResult.unavailable();
        }

        String query = buildSearchQuery(question);
        if (query.isBlank()) {
            return WebResearchResult.unavailable();
        }

        boolean chemicalQuestion = isChemicalQuestion(question);
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("api_key", apiKey);
        String location = country == null || country.isBlank() ? "" : " " + country;
        request.put("query", query + " "
                + plan.replace('_', ' ').toLowerCase(Locale.ROOT) + location);
        request.put("search_depth", "basic");
        request.put("max_results", MAX_RESULTS);
        request.put("include_answer", false);
        request.put("include_raw_content", false);
        request.put("include_published_date", true);
        if (country != null && !country.isBlank()) {
            request.put("country", country);
        }
        if (chemicalQuestion) {
            request.put("include_domains", OFFICIAL_DOMAINS);
        }

        try {
            TavilyResponse response = client.post()
                    .uri("/search")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(TavilyResponse.class);
            return toResult(response, chemicalQuestion);
        } catch (RestClientException exception) {
            return WebResearchResult.unavailable();
        }
    }

    static String buildSearchQuery(String question) {
        if (question == null) {
            return "";
        }
        String sanitized = PHONE.matcher(EMAIL.matcher(question).replaceAll(" "))
                .replaceAll(" ")
                .replaceAll("\\s+", " ")
                .trim();
        return sanitized.substring(0, Math.min(sanitized.length(), 500));
    }

    static boolean isChemicalQuestion(String question) {
        if (question == null) {
            return false;
        }
        String lower = question.toLowerCase(Locale.ROOT);
        return lower.contains("chemical")
                || lower.contains("pesticide")
                || lower.contains("insecticide")
                || lower.contains("fungicide")
                || lower.contains("herbicide")
                || lower.contains("spray")
                || lower.contains("ఏ మందు");
    }

    private WebResearchResult toResult(TavilyResponse response, boolean chemicalQuestion) {
        if (response == null || response.results() == null || response.results().isEmpty()) {
            return new WebResearchResult(
                    true,
                    false,
                    "Live web research returned no usable sources.",
                    List.of()
            );
        }

        List<WebSource> sources = new ArrayList<>();
        List<String> snippets = new ArrayList<>();
        boolean officialSourceFound = false;
        for (TavilyResult result : response.results()) {
            if (result == null || !isHttpUrl(result.url())) {
                continue;
            }
            boolean official = isOfficialUrl(result.url());
            if (chemicalQuestion && !official) {
                continue;
            }

            String title = result.title() == null || result.title().isBlank()
                    ? result.url() : result.title().trim();
            String content = result.content() == null ? "" : result.content().trim();
            if (content.isBlank()) {
                continue;
            }
            if (content.length() > MAX_SNIPPET_CHARS) {
                content = content.substring(0, MAX_SNIPPET_CHARS);
            }
            sources.add(new WebSource(title, result.url(), result.publishedDate()));
            snippets.add("Title: " + title + "\nURL: " + result.url()
                    + "\nPublished: " + safePublishedDate(result.publishedDate())
                    + "\nContent: " + content);
            officialSourceFound |= official;
        }

        if (sources.isEmpty()) {
            return new WebResearchResult(
                    true,
                    false,
                    chemicalQuestion
                            ? "No usable official pesticide or agricultural-extension sources were found."
                            : "Live web research returned no usable sources.",
                    List.of()
            );
        }
        return new WebResearchResult(
                true,
                officialSourceFound,
                String.join("\n\n---\n\n", snippets),
                List.copyOf(sources)
        );
    }

    private boolean isHttpUrl(String value) {
        try {
            URI uri = URI.create(value);
            return ("https".equalsIgnoreCase(uri.getScheme())
                    || "http".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private boolean isOfficialUrl(String value) {
        try {
            String host = URI.create(value).getHost().toLowerCase(Locale.ROOT);
            return OFFICIAL_DOMAINS.stream()
                    .anyMatch(domain -> host.equals(domain) || host.endsWith("." + domain));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private String safePublishedDate(String publishedDate) {
        return publishedDate == null || publishedDate.isBlank()
                ? "date unavailable" : publishedDate;
    }

    public record TavilyResponse(List<TavilyResult> results) {
    }

    public record TavilyResult(
            String title,
            String url,
            String content,
            @JsonProperty("published_date") String publishedDate
    ) {
    }
}
