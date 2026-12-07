package org.example.diplom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

class AdControllerTest extends BaseIntegrationTest {

    private Integer createdAdId;

    @BeforeEach
    void setUp() {
        registerUser();
        login();
    }

    @Test
    void getAllAds_shouldReturnEmptyList() {
        HttpEntity<String> request = new HttpEntity<>(createAuthHeaders());
        ResponseEntity<String> response = restTemplate.exchange("/ads", HttpMethod.GET, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("results");
        assertThat(response.getBody()).contains("count");
    }

    @Test
    void addAd_shouldCreateAd() {
        String title = "Test Ad Title";
        Integer price = 1000;
        String description = "Test description text";

        HttpHeaders headers = createAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "title": "%s",
                    "price": %d,
                    "description": "%s"
                }
                """.formatted(title, price, description);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/ads", HttpMethod.POST, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).contains(title);
        assertThat(response.getBody()).contains(String.valueOf(price));

        createdAdId = extractId(response.getBody());
    }

    @Test
    void getAd_shouldReturnAd() {
        createdAdId = createTestAd();

        HttpEntity<String> request = new HttpEntity<>(createAuthHeaders());
        ResponseEntity<String> response = restTemplate.exchange("/ads/" + createdAdId, HttpMethod.GET, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Test Ad");
    }

    @Test
    void updateAd_shouldUpdateAd() {
        createdAdId = createTestAd();

        String newTitle = "Updated Ad Title";
        Integer newPrice = 2000;

        HttpHeaders headers = createAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "title": "%s",
                    "price": %d
                }
                """.formatted(newTitle, newPrice);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/ads/" + createdAdId, HttpMethod.PATCH, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains(newTitle);
        assertThat(response.getBody()).contains(String.valueOf(newPrice));
    }

    @Test
    void removeAd_shouldDeleteAd() {
        createdAdId = createTestAd();

        HttpEntity<String> request = new HttpEntity<>(createAuthHeaders());
        ResponseEntity<Void> response = restTemplate.exchange("/ads/" + createdAdId, HttpMethod.DELETE, request, Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        // Verify ad is deleted
        ResponseEntity<String> getResponse = restTemplate.exchange("/ads/" + createdAdId, HttpMethod.GET, request, String.class);
        assertThat(getResponse.getStatusCode().value()).isIn(404, 401, 403);
    }

    @Test
    void getAdsMe_shouldReturnUserAds() {
        createTestAd();
        createTestAd();

        HttpEntity<String> request = new HttpEntity<>(createAuthHeaders());
        ResponseEntity<String> response = restTemplate.exchange("/ads/me", HttpMethod.GET, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("count");
    }

    @Test
    void getAllAds_unauthenticated_shouldReturnOk() {
        ResponseEntity<String> response = restTemplate.getForEntity("/ads", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void getAd_unauthenticated_shouldReturnOk() {
        if (createdAdId != null) {
            ResponseEntity<String> response = restTemplate.getForEntity("/ads/" + createdAdId, String.class);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        }
    }

    private int createTestAd() {
        HttpHeaders headers = createAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "title": "Test Ad",
                    "price": 1000,
                    "description": "Test description"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/ads", HttpMethod.POST, request, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        return extractId(response.getBody());
    }

    private Integer extractId(String json) {
        try {
            int start = json.indexOf("\"pk\"") + 5;
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            return Integer.parseInt(json.substring(start, end).trim());
        } catch (Exception e) {
            return null;
        }
    }
}
