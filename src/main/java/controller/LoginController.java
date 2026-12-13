package controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import dto.request.LoginRequest;
import dto.response.UserResponse;
import service.UserService;

/**
 * REST-контроллер для аутентификации пользователей.
 * <p>
 * Обрабатывает POST-запросы на /login с проверкой учётных данных
 * через AuthenticationManager и возвращает профиль пользователя.
 *
 * @author Diplom Application
 * @version 1.0
 */
@RestController
@RequestMapping("/login")
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    /**
     * Конструктор для Dependency Injection.
     *
     * @param authenticationManager менеджер аутентификации Spring Security
     * @param userService сервис для работы с пользователями
     */
    public LoginController(AuthenticationManager authenticationManager, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
    }

    /**
     * Аутентифицирует пользователя и возвращает его профиль.
     *
     * @param request DTO с логином и паролем
     * @responseClass 200 — профиль пользователя
     * @responseClass 401 — неверные учётные данные
     * @responseClass 400 — ошибка валидации данных
     */
    @PostMapping
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserResponse userResponse = userService.findByUsername(request.getUsername())
                .map(userService::toResponse)
                .orElseThrow(() -> new RuntimeException("User not found after authentication"));
        return ResponseEntity.ok(userResponse);
    }
}
