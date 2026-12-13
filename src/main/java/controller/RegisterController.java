
package controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import dto.request.RegisterRequest;
import dto.response.UserResponse;
import service.UserService;

/**
 * REST-контроллер для регистрации новых пользователей.
 * <p>
 * Обрабатывает POST-запросы на /register с валидацией данных
 * и создаёт нового пользователя с ролью USER.
 *
 * @author Diplom Application
 * @version 1.0
 */
@RestController
@RequestMapping("/register")
public class RegisterController {

    private final UserService userService;

    /**
     * Конструктор для Dependency Injection.
     *
     * @param userService сервис для работы с пользователями
     */
    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Регистрирует нового пользователя.
     *
     * @param request DTO с данными пользователя
     * @responseClass 201 — зарегистрированный пользователь
     * @responseClass 400 — ошибка валидации или занятый username
     */
    @PostMapping
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
