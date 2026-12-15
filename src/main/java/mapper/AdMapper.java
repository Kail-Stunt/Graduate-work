package mapper;

import dto.response.AdResponse;
import dto.response.ExtendedAdResponse;
import entity.Ad;
import org.springframework.stereotype.Component;

/**
 * Маппер для преобразования Ad-сущности в DTO-ответы.
 *
 * @author Diplom Application
 * @version 1.0
 */
@Component
public class AdMapper {

    /**
     * Преобразует Ad в AdResponse.
     *
     * @param ad сущность объявления
     * @return DTO с основной информацией
     */
    public AdResponse toAdResponse(Ad ad) {
        AdResponse response = new AdResponse();
        response.setPk(ad.getPk());
        response.setAuthor(ad.getAuthor().getId());
        response.setImage(addSlash(ad.getImage()));
        response.setPrice(ad.getPrice());
        response.setTitle(ad.getTitle());
        return response;
    }

    /**
     * Преобразует Ad в ExtendedAdResponse.
     *
     * @param ad сущность объявления
     * @return DTO с подробной информацией об авторе
     */
    public ExtendedAdResponse toExtendedResponse(Ad ad) {
        ExtendedAdResponse response = new ExtendedAdResponse();
        response.setPk(ad.getPk());
        response.setAuthorFirstName(ad.getAuthor().getFirstName());
        response.setAuthorLastName(ad.getAuthor().getLastName());
        response.setDescription(ad.getDescription());
        response.setEmail(ad.getAuthor().getUsername());
        response.setImage(addSlash(ad.getImage()));
        response.setPhone(ad.getAuthor().getPhone());
        response.setPrice(ad.getPrice());
        response.setTitle(ad.getTitle());
        return response;
    }

    private String addSlash(String image) {
        if (image == null || image.isBlank()) {
            return null;
        }
        return image.startsWith("/") ? image : "/" + image;
    }
}
