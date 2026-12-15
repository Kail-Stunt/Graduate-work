package config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import repository.UserRepository;

import java.util.Arrays;
import java.util.List;

/**
 * Конфигурация Spring Security для настройки аутентификации и авторизации.
 * <p>
 * Использует:
 * <ul>
 *   <li>Basic Auth для аутентификации</li>
 *   <li>Stateless сессии (без токенов)</li>
 *   <li>BCrypt для хеширования паролей</li>
 *   <li>@PreAuthorize для метод-уровневой авторизации</li>
 * </ul>
 *
 * @author Diplom Application
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final UserRepository userRepository;

    /**
     * Конструктор для Dependency Injection.
     *
     * @param userRepository репозиторий для работы с пользователями
     */
    public SecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Настраивает SecurityFilterChain с правилами доступа.
     * <p>
     * Публичные эндпоинты (без авторизации):
     * <ul>
     *   <li>/register — регистрация пользователя</li>
     *   <li>/login — аутентификация</li>
     *   <li>/ads — список всех объявлений</li>
     *   <li>/ads/{id} — просмотр объявления</li>
     *   <li>/ads/{adId}/comments — список комментариев</li>
     * </ul>
     * <p>
     * Защищённые эндпоинты (требуется авторизация):
     * <ul>
     *   <li>/ads/me — мои объявления</li>
     *   <li>/users/me — профиль пользователя</li>
     *   <li>/users/set_password — смена пароля</li>
     * </ul>
     *
     * @param http HttpSecurity для настройки
     * @return настроенная SecurityFilterChain
     * @throws Exception если ошибка конфигурации
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationManager authenticationManager) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Публичные эндпоинты
                        .requestMatchers("/register").permitAll()
                        .requestMatchers("/login").permitAll()
                        .requestMatchers("/v3/api-docs/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/api/images").permitAll()
                        .requestMatchers("/images/**").permitAll()
                        .requestMatchers("/uploads/**").permitAll()
                        .requestMatchers("/api/images/**").permitAll()

                        // Публичный просмотр объявлений и создание
                        .requestMatchers("GET", "/ads").permitAll()
                        .requestMatchers("POST", "/ads").authenticated()
                        .requestMatchers("/ads/{adId}/comments").permitAll()

                        // Требует авторизации (конкретные пути до общих)
                        .requestMatchers("/ads/me").authenticated()
                        .requestMatchers("/users/me", "/users/me/image", "/users/set_password").authenticated()

                        // Публичный просмотр отдельного объявления
                        .requestMatchers("/ads/{id}").permitAll()

                        // Все GET запросы — публичные
                        .requestMatchers("GET", "/**").permitAll()

                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(httpBasic -> httpBasic.realmName("diplom"))
                .authenticationProvider(authenticationProvider());

        return http.build();
    }

    /**
     * Настраивает UserDetailsService для загрузки пользователей из базы данных.
     *
     * @return UserDetailsService с кастомной реализацией
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }

    /**
     * Настраивает PasswordEncoder для хеширования паролей с помощью BCrypt.
     *
     * @return BCryptPasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Настраивает AuthenticationProvider для аутентификации пользователей.
     *
     * @return DaoAuthenticationProvider
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * Предоставляет AuthenticationManager для обработки аутентификации.
     *
     * @param config конфигурация аутентификации
     * @return AuthenticationManager
     * @throws Exception если ошибка получения менеджера
     */
    @Bean
    public AuthenticationManager authenticationManager(
            org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Настраивает CORS для поддержки кросс-доменных запросов.
     *
     * @return CorsConfigurationSource
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
