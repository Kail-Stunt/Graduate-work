package org.example.diplom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class AdControllerTest extends BaseIntegrationTest {

    private Integer createdAdId;

    // Minimal valid JPEG file (1x1 pixel)
    private static final byte[] DUMMY_JPEG = {
        (byte)0xFF, (byte)0xD8, (byte)0xFF, (byte)0xE0, (byte)0x00, (byte)0x10,
        (byte)0x4A, (byte)0x46, (byte)0x49, (byte)0x46, (byte)0x00, (byte)0x01,
        (byte)0x01, (byte)0x00, (byte)0x00, (byte)0x01, (byte)0x00, (byte)0x01,
        (byte)0x00, (byte)0x00, (byte)0xFF, (byte)0xD9
    };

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
    void addAd_shouldCreateAdWithMultipart() throws IOException {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        String propertiesJson = "{\"title\":\"Test Ad Title\",\"price\":1000,\"description\":\"Test description text\"}";
        
        // Send properties with application/json content-type
        HttpHeaders propertiesHeaders = new HttpHeaders();
        propertiesHeaders.setContentType(MediaType.APPLICATION_JSON);
        body.add("properties", new HttpEntity<>(propertiesJson.getBytes(), propertiesHeaders));
        
        // Add a valid JPEG file
        body.add("image", new org.springframework.core.io.ByteArrayResource(DUMMY_JPEG) {
            @Override
            public String getFilename() {
                return "test.jpg";
            }
        });

        HttpHeaders headers = new HttpHeaders();
        headers.putAll(createAuthHeaders());
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
        
        ResponseEntity<String> response = restTemplate.exchange("/ads", HttpMethod.POST, request, String.class);
        System.out.println("ADD_AD_RESPONSE: " + response.getBody());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).contains("Test Ad Title");
        assertThat(response.getBody()).contains("1000");

        createdAdId = extractId(response.getBody());
        assertThat(createdAdId).isNotNull();
    }

    @Test
    void addAd_shouldReturnBadRequestForInvalidData() {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        // title too short (less than 4 chars)
        String propertiesJson = "{\"title\":\"Ab\",\"price\":1000,\"description\":\"Test description\"}";
        body.add("properties", propertiesJson);

        HttpHeaders headers = new HttpHeaders();
        headers.putAll(createAuthHeaders());
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/ads", HttpMethod.POST, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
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

        String body = String.format("{\"title\":\"%s\",\"price\":%d}", newTitle, newPrice);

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
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        String propertiesJson = "{\"title\":\"Test Ad\",\"price\":1000,\"description\":\"Test description\"}";
        
        HttpHeaders propertiesHeaders = new HttpHeaders();
        propertiesHeaders.setContentType(MediaType.APPLICATION_JSON);
        body.add("properties", new HttpEntity<>(propertiesJson.getBytes(), propertiesHeaders));
        
        body.add("image", new org.springframework.core.io.ByteArrayResource(DUMMY_JPEG) {
            @Override
            public String getFilename() {
                return "test.jpg";
            }
        });

        HttpHeaders headers = new HttpHeaders();
        headers.putAll(createAuthHeaders());
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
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
