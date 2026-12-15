package org.example.diplom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import static org.assertj.core.api.Assertions.assertThat;

class CommentControllerTest extends BaseIntegrationTest {

    private Integer createdAdId;
    private Integer createdCommentId;

    @BeforeEach
    void setUp() {
        registerUser();
        login();
        // Create an ad to add comments to
        createdAdId = createTestAd();
    }

    @Test
    void getComments_shouldReturnEmptyList() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        HttpEntity<String> request = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange("/ads/" + createdAdId + "/comments", HttpMethod.GET, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("results");
        assertThat(response.getBody()).contains("count");
    }

    @Test
    void getComments_unauthenticated_shouldReturnOk() {
        ResponseEntity<String> response = restTemplate.getForEntity("/ads/" + createdAdId + "/comments", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void addComment_shouldCreateComment() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        String body = """
                {
                    "text": "This is a test comment"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/ads/" + createdAdId + "/comments",
                HttpMethod.POST,
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("This is a test comment");
        
        // Extract comment ID for other tests
        createdCommentId = extractCommentId(response.getBody());
        assertThat(createdCommentId).isNotNull();
    }

    @Test
    void addComment_invalidText_shouldReturnBadRequest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        // Text too short (less than 8 chars)
        String body = """
                {
                    "text": "short"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/ads/" + createdAdId + "/comments",
                HttpMethod.POST,
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void addComment_blankText_shouldReturnBadRequest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        String body = """
                {
                    "text": ""
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/ads/" + createdAdId + "/comments",
                HttpMethod.POST,
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void addComment_unauthenticated_shouldReturnUnauthorized() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "text": "This is a test comment"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/ads/" + createdAdId + "/comments",
                HttpMethod.POST,
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isIn(HttpStatus.UNAUTHORIZED, HttpStatus.FORBIDDEN);
    }

    @Test
    void updateComment_shouldUpdateComment() {
        // First create a comment
        createdCommentId = createTestComment();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        String body = """
                {
                    "text": "Updated comment text here"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/ads/" + createdAdId + "/comments/" + createdCommentId,
                HttpMethod.PATCH,
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Updated comment text here");
    }

    @Test
    void updateComment_invalidText_shouldReturnBadRequest() {
        // First create a comment
        createdCommentId = createTestComment();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        // Text too short
        String body = """
                {
                    "text": "short"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/ads/" + createdAdId + "/comments/" + createdCommentId,
                HttpMethod.PATCH,
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void deleteComment_shouldDeleteComment() {
        // First create a comment
        createdCommentId = createTestComment();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        HttpEntity<String> request = new HttpEntity<>(headers);
        ResponseEntity<Void> response = restTemplate.exchange(
                "/ads/" + createdAdId + "/comments/" + createdCommentId,
                HttpMethod.DELETE,
                request,
                Void.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        // Verify comment is deleted by getting all comments for the ad
        ResponseEntity<String> getResponse = restTemplate.exchange(
                "/ads/" + createdAdId + "/comments",
                HttpMethod.GET,
                request,
                String.class
        );
        // Should return OK with empty results
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).contains("count");
        assertThat(getResponse.getBody()).contains("0");
    }

    @Test
    void deleteComment_unauthenticated_shouldReturnUnauthorized() {
        // First create a comment
        createdCommentId = createTestComment();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/ads/" + createdAdId + "/comments/" + createdCommentId,
                HttpMethod.DELETE,
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isIn(HttpStatus.UNAUTHORIZED, HttpStatus.FORBIDDEN);
    }

    private int createTestAd() {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        String propertiesJson = "{\"title\":\"Test Ad\",\"price\":1000,\"description\":\"Test description\"}";
        
        HttpHeaders propertiesHeaders = new HttpHeaders();
        propertiesHeaders.setContentType(MediaType.APPLICATION_JSON);
        body.add("properties", new HttpEntity<>(propertiesJson.getBytes(), propertiesHeaders));
        
        body.add("image", new org.springframework.core.io.ByteArrayResource(new byte[]{
            (byte)0xFF, (byte)0xD8, (byte)0xFF, (byte)0xE0, (byte)0x00, (byte)0x10,
            (byte)0x4A, (byte)0x46, (byte)0x49, (byte)0x46, (byte)0x00, (byte)0x01,
            (byte)0x01, (byte)0x00, (byte)0x00, (byte)0x01, (byte)0x00, (byte)0x01,
            (byte)0x00, (byte)0x00, (byte)0xFF, (byte)0xD9
        }) {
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

    private int createTestComment() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        String body = """
                {
                    "text": "Test comment text"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/ads/" + createdAdId + "/comments",
                HttpMethod.POST,
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return extractCommentId(response.getBody());
    }

    private Integer extractCommentId(String json) {
        try {
            int start = json.indexOf("\"pk\"") + 5;
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            return Integer.parseInt(json.substring(start, end).trim());
        } catch (Exception e) {
            return null;
        }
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
