package org.example.diplom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

class CommentControllerTest extends BaseIntegrationTest {

    private Integer adId;
    private Integer commentId;

    @BeforeEach
    void setUp() {
        registerUser();
        login();
        adId = createTestAd();
    }

    @Test
    void getComments_empty_shouldReturnEmptyList() {
        HttpEntity<String> request = new HttpEntity<>(createAuthHeaders());
        ResponseEntity<String> response = restTemplate.exchange("/ads/" + adId + "/comments", HttpMethod.GET, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("count");
        assertThat(response.getBody()).contains("results");
    }

    @Test
    void addComment_shouldCreateComment() {
        String text = "This is a test comment";

        HttpHeaders headers = createAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "text": "%s"
                }
                """.formatted(text);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/ads/" + adId + "/comments", HttpMethod.POST, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains(text);

        commentId = extractPk(response.getBody());
    }

    @Test
    void updateComment_shouldUpdateComment() {
        commentId = createTestComment();

        String newText = "Updated comment text";

        HttpHeaders headers = createAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "text": "%s"
                }
                """.formatted(newText);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/ads/" + adId + "/comments/" + commentId,
                HttpMethod.PATCH,
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains(newText);
    }

    @Test
    void deleteComment_shouldDeleteComment() {
        commentId = createTestComment();

        HttpEntity<String> request = new HttpEntity<>(createAuthHeaders());
        ResponseEntity<Void> response = restTemplate.exchange(
                "/ads/" + adId + "/comments/" + commentId,
                HttpMethod.DELETE,
                request,
                Void.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void getComments_unauthenticated_shouldReturnOk() {
        createTestComment();

        ResponseEntity<String> response = restTemplate.getForEntity("/ads/" + adId + "/comments", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void addComment_unauthenticated_shouldReturnUnauthorized() {
        String text = "Unauthorized comment";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "text": "%s"
                }
                """.formatted(text);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/ads/" + adId + "/comments",
                HttpMethod.POST,
                request,
                String.class
        );

        assertThat(response.getStatusCode().value()).isIn(401, 403);
    }

    private int createTestAd() {
        HttpHeaders headers = createAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "title": "Test Ad for Comments",
                    "price": 500,
                    "description": "Description for comment test"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/ads", HttpMethod.POST, request, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        return extractPk(response.getBody());
    }

    private int createTestComment() {
        String text = "Test comment text";

        HttpHeaders headers = createAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "text": "%s"
                }
                """.formatted(text);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/ads/" + adId + "/comments",
                HttpMethod.POST,
                request,
                String.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        return extractPk(response.getBody());
    }

    private int extractPk(String json) {
        try {
            int start = json.indexOf("\"pk\"") + 5;
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            return Integer.parseInt(json.substring(start, end).trim());
        } catch (Exception e) {
            return 0;
        }
    }
}
