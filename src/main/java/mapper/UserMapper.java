package mapper;

import dto.response.UserResponse;
import entity.User;
import org.springframework.stereotype.Component;

/**
 * Маппер для преобразования User-сущности в DTO-ответы.
 *
 * @author Diplom Application
 * @version 1.0
 */
@Component
public class UserMapper {

    /**
     * Преобразует User в UserResponse.
     *
     * @param user сущность пользователя
     * @return DTO с данными профиля
     */
    public UserResponse toResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getUsername());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole() != null ? user.getRole().name() : null);
        response.setImage(addSlash(user.getImage()));
        return response;
    }

    private String addSlash(String image) {
        if (image == null || image.isBlank()) {
            return null;
        }
        return image.startsWith("/") ? image : "/" + image;
    }
}
