package org.example.diplom;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = DiplomApplication.class)
@ActiveProfiles("test")
@Import(TestSecurityConfig.class)
abstract class BaseIntegrationTest {

    @LocalServerPort
    protected int port;

    @Autowired
    protected TestRestTemplate restTemplate;

    protected String testUsername = "testuser_integration";
    protected String testPassword = "testpassword123";

    @BeforeEach
    void setUpSecurity() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
    }

    protected String getBasicAuth(String username, String password) {
        return java.util.Base64.getEncoder().encodeToString(
                (username + ":" + password).getBytes());
    }

    protected HttpHeaders createAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));
        return headers;
    }

    protected void registerUser() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "username": "%s",
                    "password": "%s",
                    "firstName": "Test",
                    "lastName": "User",
                    "phone": "+7 999 123-45-67"
                }
                """.formatted(testUsername, testPassword);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        restTemplate.postForEntity("/register", request, String.class);
    }

    protected void login() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "username": "%s",
                    "password": "%s"
                }
                """.formatted(testUsername, testPassword);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        org.springframework.http.ResponseEntity<String> response = restTemplate.postForEntity("/login", request, String.class);
        System.out.println("LOGIN: " + response.getStatusCodeValue());
        assertThat(response.getStatusCode().value()).isBetween(200, 299);
    }

    protected void loginWithPassword(String password) {
        loginWithPassword(testUsername, password);
    }

    protected void loginWithPassword(String username, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {
                    "username": "%s",
                    "password": "%s"
                }
                """.formatted(username, password);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        org.springframework.http.ResponseEntity<String> response = restTemplate.postForEntity("/login", request, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
