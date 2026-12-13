package service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import dto.request.NewPasswordRequest;
import dto.request.RegisterRequest;
import dto.request.UpdateUserRequest;
import dto.response.UserResponse;
import entity.User;
import entity.UserRole;
import mapper.UserMapper;
import repository.UserRepository;

import java.util.Optional;

/**
 * Сервис для управления пользователями.
 * <p>
 * Предоставляет бизнес-логику для:
 * <ul>
 *   <li>Регистрации новых пользователей</li>
 *   <li>Управления профилем (обновление данных, аватар)</li>
 *   <li>Управления паролем</li>
 *   <li>Получения текущего пользователя из SecurityContext</li>
 * </ul>
 *
 * @author Diplom Application
 * @version 1.0
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    /**
     * Конструктор для Dependency Injection.
     *
     * @param userRepository репозиторий пользователей
     * @param passwordEncoder encoder для хеширования паролей
     * @param userMapper маппер User → DTO
     */
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    /**
     * Регистрирует нового пользователя с ролью USER.
     *
     * @param request DTO с данными пользователя
     * @return зарегистрированный пользователь
     * @throws IllegalArgumentException если username уже занят
     */
    @PreAuthorize("permitAll()")
    public UserResponse register(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        if (request.getRole() != null && !request.getRole().isBlank()) {
            user.setRole(UserRole.valueOf(request.getRole()));
        } else {
            user.setRole(UserRole.USER);
        }

        User saved = userRepository.save(user);
        return userMapper.toResponse(saved);
    }

    /**
     * Возвращает профиль текущего пользователя.
     *
     * @responseClass 200 — данные профиля
     */
    @PreAuthorize("isAuthenticated()")
    public UserResponse getUser() {
        User currentUser = getCurrentUser();
        return userMapper.toResponse(currentUser);
    }

    /**
     * Обновляет данные профиля текущего пользователя.
     *
     * @param request DTO с обновляемыми данными
     * @return обновлённый профиль
     */
    @PreAuthorize("isAuthenticated()")
    public UserResponse updateUser(UpdateUserRequest request) {
        User currentUser = getCurrentUser();

        if (request.getFirstName() != null) {
            currentUser.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            currentUser.setLastName(request.getLastName());
        }
        if (request.getPhone() != null) {
            currentUser.setPhone(request.getPhone());
        }

        User saved = userRepository.save(currentUser);
        return userMapper.toResponse(saved);
    }

    /**
     * Обновляет аватар текущего пользователя.
     *
     * @param imagePath путь к изображению
     */
    @PreAuthorize("isAuthenticated()")
    public void updateUserImage(String imagePath) {
        User currentUser = getCurrentUser();
        currentUser.setImage(imagePath);
        userRepository.save(currentUser);
    }

    /**
     * Устанавливает или меняет пароль текущего пользователя.
     *
     * @param request DTO с текущим и новым паролем
     * @throws IllegalArgumentException если текущий пароль неверный
     */
    @PreAuthorize("isAuthenticated()")
    public void setPassword(NewPasswordRequest request) {
        User currentUser = getCurrentUser();

        if (!passwordEncoder.matches(request.getCurrentPassword(), currentUser.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);
    }

    /**
     * Возвращает пользователя по username.
     *
     * @param username имя пользователя
     * @return Optional с пользователем или пустой Optional
     */
    @PreAuthorize("permitAll()")
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Возвращает текущего авторизованного пользователя из SecurityContext.
     *
     * @return пользователь
     * @throws RuntimeException если пользователь не найден в базе
     */
    @PreAuthorize("isAuthenticated()")
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public UserResponse toResponse(User user) {
        return userMapper.toResponse(user);
    }
}
