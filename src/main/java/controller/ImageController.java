package controller;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import service.ImageService;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.UUID;

/**
 * REST-контроллер для управления изображениями.
 * <p>
 * Предоставляет эндпоинты для:
 * <ul>
 *   <li>Загрузки изображений (POST /api/images)</li>
 *   <li>Получения изображений по имени (GET /api/images/{name})</li>
 *   <li>Удаления изображений (DELETE /api/images/{name})</li>
 * </ul>
 *
 * @author Diplom Application
 * @version 1.0
 */
@RestController
@RequestMapping("/api/images")
public class ImageController {

    private final ImageService imageService;

    /**
     * Конструктор для Dependency Injection.
     *
     * @param imageService сервис для работы с изображениями
     */
    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    /**
     * Загружает изображение на сервер.
     *
     * @param file загружаемый файл (JPEG, PNG, GIF, WebP)
     * @responseClass 200 — имя сохранённого файла
     * @responseClass 400 — неверный тип файла или пустой файл
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        String imageName = imageService.storeImage(file);
        return ResponseEntity.ok(imageName);
    }

    /**
     * Возвращает изображение по имени.
     *
     * @param imageName имя файла изображения
     * @responseClass 200 — изображение с правильным ContentType
     * @responseClass 404 — файл не найден
     */
    @GetMapping("/{imageName}")
    public ResponseEntity<Resource> getImage(@PathVariable String imageName) throws IOException {
        Resource resource = imageService.getResource(imageName);
        if (resource == null || !resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        String contentType = getContentType(imageName);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    /**
     * Удаляет изображение по имени.
     *
     * @param imageName имя удаляемого файла
     * @responseClass 204 — файл успешно удалён
     */
    @DeleteMapping("/{imageName}")
    public ResponseEntity<Void> deleteImage(@PathVariable String imageName) {
        imageService.deleteImage(imageName);
        return ResponseEntity.noContent().build();
    }

    /**
     * Определяет MIME-тип на основе расширения файла.
     *
     * @param imageName имя файла
     * @return MIME-тип изображения
     */
    private String getContentType(String imageName) {
        if (imageName.toLowerCase().endsWith(".png")) {
            return MediaType.IMAGE_PNG_VALUE;
        } else if (imageName.toLowerCase().endsWith(".gif")) {
            return MediaType.IMAGE_GIF_VALUE;
        } else if (imageName.toLowerCase().endsWith(".webp")) {
            return "image/webp";
        }
        return MediaType.IMAGE_JPEG_VALUE;
    }
}
