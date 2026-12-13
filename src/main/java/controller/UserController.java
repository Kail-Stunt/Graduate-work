package controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import dto.request.NewPasswordRequest;
import dto.request.UpdateUserRequest;
import dto.response.UserResponse;
import service.ImageService;
import service.UserService;

import java.io.IOException;

/**
 * REST-контроллер для управления профилем пользователя.
 * <p>
 * Предоставляет эндпоинты для:
 * <ul>
 *   <li>Получения профиля пользователя</li>
 *   <li>Обновления данных профиля</li>
 *   <li>Загрузки аватара</li>
 *   <li>Установки/смены пароля</li>
 * </ul>
 *
 * @author Diplom Application
 * @version 1.0
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final ImageService imageService;

    /**
     * Конструктор для Dependency Injection.
     *
     * @param userService сервис для работы с пользователями
     * @param imageService сервис для работы с изображениями
     */
    public UserController(UserService userService, ImageService imageService) {
        this.userService = userService;
        this.imageService = imageService;
    }

    /**
     * Возвращает профиль текущего авторизованного пользователя.
     *
     * @responseClass 200 — данные профиля пользователя
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getUser() {
        UserResponse response = userService.getUser();
        return ResponseEntity.ok(response);
    }

    /**
     * Обновляет данные профиля текущего пользователя.
     *
     * @param request DTO с обновляемыми данными (firstName, lastName, phone)
     * @responseClass 200 — обновлённый профиль пользователя
     */
    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateUser(@Valid @RequestBody UpdateUserRequest request) {
        UserResponse response = userService.updateUser(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Обновляет аватар текущего пользователя.
     *
     * @param image новое изображение (JPEG, PNG, GIF, WebP)
     * @responseClass 200 — изображение успешно обновлено
     * @responseClass 400 — неверный тип файла
     */
    @PatchMapping("/me/image")
    public ResponseEntity<Void> updateUserImage(@RequestParam("image") MultipartFile image) throws IOException {
        String imagePath = imageService.storeImage(image);
        userService.updateUserImage(imagePath);
        return ResponseEntity.ok().build();
    }

    /**
     * Устанавливает или меняет пароль текущего пользователя.
     *
     * @param request DTO с текущим и новым паролем
     * @responseClass 200 — пароль успешно изменён
     * @responseClass 400 — неверный текущий пароль
     */
    @PostMapping("/set_password")
    public ResponseEntity<Void> setPassword(@Valid @RequestBody NewPasswordRequest request) {
        userService.setPassword(request);
        return ResponseEntity.ok().build();
    }
}
