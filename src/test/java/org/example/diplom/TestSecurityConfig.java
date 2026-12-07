package org.example.diplom;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;
import repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

@TestConfiguration
public class TestSecurityConfig {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public TestSecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Bean
    @Primary
    public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/**").permitAll()
                )
                .addFilterBefore(new TestAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    public class TestAuthenticationFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                        FilterChain filterChain) throws ServletException, IOException {
            String header = request.getHeader("Authorization");

            if (header != null && header.startsWith("Basic ")) {
                try {
                    String encodedCredentials = header.substring(6);
                    String credentials = new String(java.util.Base64.getDecoder().decode(encodedCredentials));
                    String[] parts = credentials.split(":", 2);

                    if (parts.length == 2) {
                        String username = parts[0];
                        String password = parts[1];

                        userRepository.findByUsername(username).ifPresent(user -> {
                            boolean matches = passwordEncoder.matches(password, user.getPassword());
                            System.out.println("DEBUG: username=" + username + ", password=" + password + ", stored=" + user.getPassword() + ", matches=" + matches);
                            if (matches) {
                                Authentication auth = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                                        user, password, Collections.emptyList());
                                SecurityContextHolder.getContext().setAuthentication(auth);
                                System.out.println("SET AUTH for " + username);
                            } else {
                                System.out.println("NO MATCH for " + username);
                            }
                        });
                    }
                } catch (Exception e) {
                    // Ignore
                }
            }

            filterChain.doFilter(request, response);
        }
    }
}
