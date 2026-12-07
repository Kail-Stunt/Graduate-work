package org.example.diplom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

class UserControllerTest extends BaseIntegrationTest {

    @BeforeEach
    void setUp() {
        String uniqueUsername = "uc" + System.nanoTime() % 100000;
        testUsername = uniqueUsername;
        registerUser();
        login();
    }

    @Test
    void getUser_shouldReturnUser() {
        HttpEntity<String> request = new HttpEntity<>(createAuthHeaders());
        ResponseEntity<String> response = restTemplate.exchange("/users/me", HttpMethod.GET, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains(testUsername);
        assertThat(response.getBody()).contains("Test");
    }

    @Test
    void getUser_unauthenticated_shouldReturnUnauthorized() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/me", HttpMethod.GET, request, String.class);

        assertThat(response.getStatusCode().value()).isIn(401, 403);
    }

    @Test
    void updateUser_shouldReturnUpdatedUser() {
        String newFirstName = "UpdatedFirst";
        String newLastName = "UpdatedLast";
        String newPhone = "+7 999 999-99-99";

        HttpHeaders headers = createAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "firstName": "%s",
                    "lastName": "%s",
                    "phone": "%s"
                }
                """.formatted(newFirstName, newLastName, newPhone);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/me", HttpMethod.PATCH, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains(newFirstName);
        assertThat(response.getBody()).contains(newLastName);
        assertThat(response.getBody()).contains(newPhone);
    }

    @Test
    void setPassword_shouldSucceed() {
        String uniqueUsername = testUsername + "_pwd_test";
        String oldPassword = "password123";
        String newPassword = "newpassword123";
        
        // Register unique user
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String registerBody = """
                {
                    "username": "%s",
                    "password": "%s",
                    "firstName": "Test",
                    "lastName": "User",
                    "phone": "+7 999 123-45-67"
                }
                """.formatted(uniqueUsername, oldPassword);
        restTemplate.postForEntity("/register", new HttpEntity<>(registerBody, headers), String.class);
        
        // Login
        String loginBody = """
                {
                    "username": "%s",
                    "password": "%s"
                }
                """.formatted(uniqueUsername, oldPassword);
        ResponseEntity<String> loginResponse = restTemplate.postForEntity("/login", new HttpEntity<>(loginBody, headers), String.class);
        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        
        // Create auth headers with unique user
        headers.set("Authorization", "Basic " + getBasicAuth(uniqueUsername, oldPassword));

        String body = """
                {
                    "currentPassword": "%s",
                    "newPassword": "%s"
                }
                """.formatted(oldPassword, newPassword);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/set_password", HttpMethod.POST, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Verify new password works
        loginWithPassword(uniqueUsername, newPassword);
    }

    @Test
    void setPassword_wrongCurrentPassword_shouldReturnBadRequest() {
        HttpHeaders headers = createAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "currentPassword": "wrongpassword",
                    "newPassword": "newpassword123"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/set_password", HttpMethod.POST, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
