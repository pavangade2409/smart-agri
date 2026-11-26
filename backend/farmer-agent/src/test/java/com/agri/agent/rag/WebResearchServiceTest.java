package com.agri.agent.rag;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.HttpMethod.POST;

class WebResearchServiceTest {

    @Test
    void removesContactDetailsBeforeBuildingSearchQuery() {
        String query = WebResearchService.buildSearchQuery(
                "My tomato leaves are yellow. Call me at +91 98765 43210 or email farmer@example.com"
        );

        assertTrue(query.contains("tomato"));
        assertFalse(query.contains("98765"));
        assertFalse(query.contains("farmer@example.com"));
    }

    @Test
    void detectsChemicalQuestionsForOfficialOnlySearch() {
        assertTrue(WebResearchService.isChemicalQuestion(
                "Which pesticide should I use on cotton?"
        ));
        assertFalse(WebResearchService.isChemicalQuestion(
                "Why are my cotton plants growing slowly?"
        ));
    }

    @Test
    void reportsWhenLiveSearchIsNotConfigured() {
        WebResearchService service = new WebResearchService(
                RestClient.builder(),
                "",
                "https://api.tavily.com",
                "india"
        );

        WebResearchResult result = service.research(
                "My crop is growing poorly",
                "CROP_HEALTH_ANALYSIS"
        );

        assertFalse(result.available());
        assertTrue(result.sources().isEmpty());
    }

    @Test
    void searchesOfficialSourcesForChemicalQuestionsAndReturnsCitations() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        WebResearchService service = new WebResearchService(
                builder,
                "test-api-key",
                "https://tavily.test",
                "india"
        );
        server.expect(requestTo("https://tavily.test/search"))
                .andExpect(method(POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.include_domains[0]").value("ppqs.gov.in"))
                .andRespond(withSuccess("""
                        {
                          "results": [{
                            "title": "Official crop protection guide",
                            "url": "https://ppqs.gov.in/guide",
                            "content": "Use only products registered for the crop.",
                            "published_date": "2026-10-01"
                          }, {
                            "title": "Unverified product advice",
                            "url": "https://example.com/advice",
                            "content": "Use product X."
                          }]
                        }
                        """, MediaType.APPLICATION_JSON));

        WebResearchResult result = service.research(
                "Which pesticide can I use on cotton?",
                "CROP_HEALTH_ANALYSIS"
        );

        server.verify();
        assertTrue(result.available());
        assertTrue(result.officialSourceFound());
        assertEquals(1, result.sources().size());
        assertEquals("https://ppqs.gov.in/guide", result.sources().getFirst().url());
        assertFalse(result.context().contains("Use product X"));
    }
}
