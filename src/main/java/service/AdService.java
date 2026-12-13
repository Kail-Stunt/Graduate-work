package service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import dto.request.CreateOrUpdateAdRequest;
import dto.response.AdResponse;
import dto.response.AdsResponse;
import dto.response.ExtendedAdResponse;
import entity.Ad;
import entity.User;
import mapper.AdMapper;
import repository.AdRepository;
import repository.CommentRepository;
import repository.UserRepository;

import java.util.List;

/**
 * Сервис для управления объявлениями.
 * <p>
 * Предоставляет бизнес-логику для:
 * <ul>
 *   <li>Создания, обновления и удаления объявлений</li>
 *   <li>Получения списка объявлений</li>
 *   <li>Проверки прав доступа (автор может редактировать/удалять)</li>
 * </ul>
 *
 * @author Diplom Application
 * @version 1.0
 */
@Service
public class AdService {

    public final AdRepository adRepository;
    private final UserRepository userRepository;
    private final ImageService imageService;
    private final AdMapper adMapper;
    private final CommentRepository commentRepository;

    /**
     * Конструктор для Dependency Injection.
     *
     * @param adRepository репозиторий объявлений
     * @param userRepository репозиторий пользователей
     * @param imageService сервис для работы с изображениями
     * @param adMapper маппер Ad → DTO
     * @param commentRepository репозиторий комментариев
     */
    public AdService(AdRepository adRepository, UserRepository userRepository, ImageService imageService, AdMapper adMapper, CommentRepository commentRepository) {
        this.adRepository = adRepository;
        this.userRepository = userRepository;
        this.imageService = imageService;
        this.adMapper = adMapper;
        this.commentRepository = commentRepository;
    }

    /**
     * Возвращает список всех объявлений с пагинацией.
     *
     * @responseClass 200 — список объявлений и общее количество
     */
    @PreAuthorize("permitAll()")
    public AdsResponse getAllAds() {
        List<Ad> ads = adRepository.findAll();
        List<AdResponse> adResponses = ads.stream()
                .map(adMapper::toAdResponse)
                .toList();
        AdsResponse response = new AdsResponse();
        response.setCount((int) adRepository.count());
        response.setResults(adResponses);
        return response;
    }

    /**
     * Создаёт новое объявление для автора.
     *
     * @param request DTO с данными объявления
     * @param author автор объявления
     * @param imagePath путь к изображению (или null)
     * @return созданное объявление в формате DTO
     */
    @PreAuthorize("isAuthenticated()")
    public AdResponse addAd(CreateOrUpdateAdRequest request, User author, String imagePath) {
        Ad ad = new Ad();
        ad.setAuthor(author);
        ad.setImage(imagePath);
        ad.setPrice(request.getPrice());
        ad.setTitle(request.getTitle());
        ad.setDescription(request.getDescription());

        Ad saved = adRepository.save(ad);
        return adMapper.toAdResponse(saved);
    }

    /**
     * Обновляет объявление, если пользователь является автором.
     *
     * @param adId ID объявления
     * @param request DTO с обновляемыми данными
     * @param author текущий пользователь
     * @return обновлённое объявление
     * @throws AccessDeniedException если пользователь не является автором
     * @throws RuntimeException если объявление не найдено
     */
    @PreAuthorize("isAuthenticated()")
    public AdResponse updateAd(Integer adId, CreateOrUpdateAdRequest request, User author) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Ad not found"));

        if (!ad.getAuthor().getId().equals(author.getId())) {
            throw new AccessDeniedException("You can only update your own ads");
        }

        if (request.getTitle() != null) {
            ad.setTitle(request.getTitle());
        }
        if (request.getPrice() != null) {
            ad.setPrice(request.getPrice());
        }
        if (request.getDescription() != null) {
            ad.setDescription(request.getDescription());
        }

        Ad saved = adRepository.save(ad);
        return adMapper.toAdResponse(saved);
    }

    /**
     * Обновляет изображение объявления, если пользователь является автором.
     *
     * @param adId ID объявления
     * @param imagePath путь к новому изображению
     * @param author текущий пользователь
     * @throws AccessDeniedException если пользователь не является автором
     * @throws RuntimeException если объявление не найдено
     */
    @PreAuthorize("isAuthenticated()")
    public void updateAdImage(Integer adId, String imagePath, User author) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Ad not found"));

        if (!ad.getAuthor().getId().equals(author.getId())) {
            throw new AccessDeniedException("You can only update your own ad images");
        }

        if (ad.getImage() != null) {
            imageService.deleteImage(ad.getImage());
        }

        ad.setImage(imagePath);
        adRepository.save(ad);
    }

    /**
     * Удаляет объявление и все связанные комментарии, если пользователь является автором.
     *
     * @param adId ID объявления
     * @param author текущий пользователь
     * @throws AccessDeniedException если пользователь не является автором
     * @throws RuntimeException если объявление не найдено
     */
    @PreAuthorize("isAuthenticated()")
    public void removeAd(Integer adId, User author) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Ad not found"));

        if (!ad.getAuthor().getId().equals(author.getId())) {
            throw new AccessDeniedException("You can only delete your own ads");
        }

        commentRepository.deleteByAd(ad);
        adRepository.delete(ad);
    }

    /**
     * Возвращает объявление по ID с подробной информацией об авторе.
     *
     * @param adId ID объявления
     * @return подробная информация об объявлении
     * @throws RuntimeException если объявление не найдено
     */
    @PreAuthorize("permitAll()")
    public ExtendedAdResponse getAd(Integer adId) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Ad not found"));
        return adMapper.toExtendedResponse(ad);
    }

    /**
     * Возвращает все объявления пользователя.
     *
     * @param user пользователь
     * @return список объявлений пользователя
     */
    @PreAuthorize("isAuthenticated()")
    public AdsResponse getAdsByUser(User user) {
        List<Ad> ads = adRepository.findByAuthor(user);
        List<AdResponse> adResponses = ads.stream()
                .map(adMapper::toAdResponse)
                .toList();
        AdsResponse response = new AdsResponse();
        response.setCount(ads.size());
        response.setResults(adResponses);
        return response;
    }

    /**
     * Возвращает объявление по ID (без подробной информации об авторе).
     *
     * @param adId ID объявления
     * @return объявление или исключение если не найдено
     * @throws RuntimeException если объявление не найдено
     */
    @PreAuthorize("permitAll()")
    public Ad getAdById(Integer adId) {
        return adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Ad not found"));
    }
}
