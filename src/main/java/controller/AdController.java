package controller;

import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import dto.request.CreateOrUpdateAdRequest;
import dto.response.AdResponse;
import dto.response.AdsResponse;
import dto.response.ExtendedAdResponse;
import entity.User;
import service.AdService;
import service.ImageService;
import service.UserService;

import java.io.IOException;

/**
 * REST-контроллер для управления объявлениями.
 * <p>
 * Предоставляет эндпоинты для:
 * <ul>
 *   <li>Получения списка всех объявлений</li>
 *   <li>Создания, обновления и удаления объявлений</li>
 *   <li>Получения объявлений текущего пользователя</li>
 *   <li>Загрузки изображений для объявлений</li>
 * </ul>
 *
 * @author Diplom Application
 * @version 1.0
 */
@RestController
@RequestMapping("/ads")
public class AdController {

    private final AdService adService;
    private final UserService userService;
    private final ImageService imageService;

    /**
     * Конструктор для Dependency Injection.
     *
     * @param adService сервис для работы с объявлениями
     * @param userService сервис для работы с пользователями
     * @param imageService сервис для работы с изображениями
     */
    public AdController(AdService adService, UserService userService, ImageService imageService) {
        this.adService = adService;
        this.userService = userService;
        this.imageService = imageService;
    }

    /**
     * Возвращает список всех объявлений.
     *
     * @responseClass 200 — список объявлений с пагинацией
     */
    @GetMapping
    public ResponseEntity<AdsResponse> getAllAds() {
        AdsResponse response = adService.getAllAds();
        return ResponseEntity.ok(response);
    }

    /**
     * Возвращает объявления текущего пользователя.
     *
     * @responseClass 200 — объявления авторизованного пользователя
     */
    @GetMapping("/me")
    public ResponseEntity<AdsResponse> getAdsMe() {
        User currentUser = userService.getCurrentUser();
        AdsResponse response = adService.getAdsByUser(currentUser);
        return ResponseEntity.ok(response);
    }

    /**
     * Создаёт новое объявление для авторизованного пользователя.
     *
     * @param request DTO с данными объявления (title, price, description)
     * @param image изображение объявления
     * @responseClass 201 — созданное объявление
     * @responseClass 400 — ошибка валидации
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AdResponse> addAd(
            @RequestPart("properties") @Valid CreateOrUpdateAdRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {
        User currentUser = userService.getCurrentUser();
        String imagePath = image != null ? imageService.storeImage(image) : null;
        AdResponse response = adService.addAd(request, currentUser, imagePath);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Возвращает объявление по ID.
     *
     * @param id ID объявления
     * @responseClass 200 — подробная информация об объявлении
     */
    @GetMapping("/{id}")
    public ResponseEntity<ExtendedAdResponse> getAd(@PathVariable Integer id) {
        ExtendedAdResponse response = adService.getAd(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Обновляет объявление текущего пользователя.
     *
     * @param id ID объявления
     * @param request DTO с обновляемыми данными
     * @responseClass 200 — обновлённое объявление
     * @responseClass 403 — пользователь не является автором
     */
    @PatchMapping("/{id}")
    public ResponseEntity<AdResponse> updateAd(
            @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateAdRequest request) {
        User currentUser = userService.getCurrentUser();
        AdResponse response = adService.updateAd(id, request, currentUser);
        return ResponseEntity.ok(response);
    }

    /**
     * Удаляет объявление текущего пользователя.
     *
     * @param id ID объявления
     * @responseClass 204 — объявление успешно удалено
     * @responseClass 403 — пользователь не является автором
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeAd(@PathVariable Integer id) {
        User currentUser = userService.getCurrentUser();
        adService.removeAd(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    /**
     * Обновляет изображение объявления.
     *
     * @param id ID объявления
     * @param image новое изображение
     * @responseClass 200 — изображение успешно обновлено
     * @responseClass 400 — неверный тип файла
     */
    @PatchMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Resource> updateImage(
            @PathVariable Integer id,
            @RequestPart("image") MultipartFile image) throws IOException {
        User currentUser = userService.getCurrentUser();
        String imagePath = imageService.storeImage(image);
        adService.updateAdImage(id, imagePath, currentUser);
        Resource resource = imageService.getResource(imagePath);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(resource);
    }
}
