package org.example.diplom;

import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

class RegisterControllerTest extends BaseIntegrationTest {

    @Test
    void register_shouldReturnCreated() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "username": "newuser",
                    "password": "password123",
                    "firstName": "John",
                    "lastName": "Doe",
                    "phone": "+7 999 123-45-67"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity("/register", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).contains("id");
        assertThat(response.getBody()).contains("newuser");
    }

    @Test
    void register_duplicateUsername_shouldReturnBadRequest() {
        registerUser();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "username": "%s",
                    "password": "password123",
                    "firstName": "Another",
                    "lastName": "User",
                    "phone": "+7 999 123-45-67"
                }
                """.formatted(testUsername);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity("/register", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void register_invalidData_shouldReturnBadRequest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "username": "ab",
                    "password": "short",
                    "firstName": "",
                    "lastName": "",
                    "phone": "invalid"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity("/register", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
