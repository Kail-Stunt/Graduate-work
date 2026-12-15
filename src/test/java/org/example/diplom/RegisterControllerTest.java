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
                    "username": "newuser_test",
                    "password": "password123",
                    "firstName": "John",
                    "lastName": "Doe",
                    "phone": "+7 999 123-45-67"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity("/register", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).contains("newuser_test");
        assertThat(response.getBody()).contains("John");
    }

    @Test
    void register_duplicateUsername_shouldReturnBadRequest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "username": "newuser_test",
                    "password": "password123",
                    "firstName": "John",
                    "lastName": "Doe",
                    "phone": "+7 999 123-45-67"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        restTemplate.postForEntity("/register", request, String.class);

        // Try to register same username again
        ResponseEntity<String> response = restTemplate.postForEntity("/register", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void register_invalidData_shouldReturnBadRequest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // username too short (less than 4 chars)
        String body = """
                {
                    "username": "ab",
                    "password": "password123",
                    "firstName": "John",
                    "lastName": "Doe",
                    "phone": "+7 999 123-45-67"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity("/register", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void register_missingFields_shouldReturnBadRequest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Missing firstName and lastName
        String body = """
                {
                    "username": "newuser_test2",
                    "password": "password123"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity("/register", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
