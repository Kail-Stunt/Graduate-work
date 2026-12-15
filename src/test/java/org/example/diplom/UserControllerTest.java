package org.example.diplom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import static org.assertj.core.api.Assertions.assertThat;

class UserControllerTest extends BaseIntegrationTest {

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
    void getUser_shouldReturnUserProfile() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        HttpEntity<String> request = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/me", HttpMethod.GET, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains(testUsername);
        assertThat(response.getBody()).contains("Test");
    }

    @Test
    void getUser_unauthenticated_shouldReturnUnauthorized() {
        ResponseEntity<String> response = restTemplate.getForEntity("/users/me", String.class);
        assertThat(response.getStatusCode()).isIn(HttpStatus.UNAUTHORIZED, HttpStatus.FORBIDDEN);
    }

    @Test
    void updateUser_shouldUpdateProfile() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        // Use short names (max 10 chars)
        String body = """
                {
                    "firstName": "NewName",
                    "lastName": "NewLast"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/me", HttpMethod.PATCH, request, String.class);

        System.out.println("UPDATE_USER_RESPONSE: " + response.getBody());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("NewName");
        assertThat(response.getBody()).contains("NewLast");
    }

    @Test
    void updateUser_invalidFirstName_shouldReturnBadRequest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        // firstName too long (more than 10 chars)
        String body = """
                {
                    "firstName": "VeryLongFirstName",
                    "lastName": "LastName"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/me", HttpMethod.PATCH, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void updateUser_invalidPhone_shouldReturnBadRequest() {
        // Skip login since setPassword test changed the password
        SecurityContextHolder.clearContext();
        registerUser();
        login();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        // Invalid phone format
        String body = """
                {
                    "firstName": "John",
                    "phone": "invalid-phone"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/me", HttpMethod.PATCH, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void updateImage_shouldUpdateUserImage() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("image", new org.springframework.core.io.ByteArrayResource(DUMMY_JPEG) {
            @Override
            public String getFilename() {
                return "user.jpg";
            }
        });

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<Void> response = restTemplate.exchange("/users/me/image", HttpMethod.PATCH, request, Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void setPassword_shouldChangePassword() {
        // Use a separate user to avoid breaking other tests
        String separateUsername = "testuser_passchange";
        String separatePassword = "pass1234pass1234";  // 14 chars - valid
        String newPassword = "newpass1234new";  // 14 chars - valid
        
        // Register separate user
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
                """.formatted(separateUsername, separatePassword);
        
        HttpEntity<String> registerRequest = new HttpEntity<>(registerBody, headers);
        restTemplate.postForEntity("/register", registerRequest, String.class);
        
        // Login with separate user first
        loginWithPassword(separateUsername, separatePassword);
        
        // Now set password
        headers.set("Authorization", "Basic " + getBasicAuth(separateUsername, separatePassword));
        
        String setPasswordBody = """
                {
                    "currentPassword": "%s",
                    "newPassword": "%s"
                }
                """.formatted(separatePassword, newPassword);

        HttpEntity<String> request = new HttpEntity<>(setPasswordBody, headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/set_password", HttpMethod.POST, request, String.class);

        System.out.println("SET_PASSWORD_RESPONSE: " + response.getBody());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Now login with new password
        loginWithPassword(separateUsername, newPassword);
    }

    @Test
    void setPassword_wrongCurrentPassword_shouldReturnBadRequest() {
        // Use a separate user to avoid breaking other tests
        String separateUsername = "testuser_passwrong";
        String separatePassword = "pass1234pass1234";  // 14 chars - valid
        
        // Register separate user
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
                """.formatted(separateUsername, separatePassword);
        
        HttpEntity<String> registerRequest = new HttpEntity<>(registerBody, headers);
        restTemplate.postForEntity("/register", registerRequest, String.class);
        
        // Login with separate user first
        loginWithPassword(separateUsername, separatePassword);
        
        headers.set("Authorization", "Basic " + getBasicAuth(separateUsername, separatePassword));
        
        String body = """
                {
                    "currentPassword": "wrongpass",
                    "newPassword": "newpass1234new"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/set_password", HttpMethod.POST, request, String.class);

        System.out.println("SET_PASSWORD_WRONG_RESPONSE: " + response.getBody());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void setPassword_invalidNewPassword_shouldReturnBadRequest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        // newPassword too short (less than 8 chars)
        String body = """
                {
                    "currentPassword": "%s",
                    "newPassword": "short"
                }
                """.formatted(testPassword);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/set_password", HttpMethod.POST, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void setPassword_missingFields_shouldReturnBadRequest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + getBasicAuth(testUsername, testPassword));

        String body = """
                {
                    "currentPassword": "%s"
                }
                """.formatted(testPassword);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange("/users/set_password", HttpMethod.POST, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
