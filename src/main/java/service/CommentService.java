package service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import dto.request.CreateOrUpdateCommentRequest;
import dto.response.CommentResponse;
import dto.response.CommentsResponse;
import entity.Ad;
import entity.Comment;
import entity.User;
import mapper.CommentMapper;
import repository.AdRepository;
import repository.CommentRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис для управления комментариями к объявлениям.
 * <p>
 * Предоставляет бизнес-логику для:
 * <ul>
 *   <li>Добавления комментариев к объявлениям</li>
 *   <li>Получения списка комментариев</li>
 *   <li>Обновления и удаления комментариев (только автором)</li>
 * </ul>
 *
 * @author Diplom Application
 * @version 1.0
 */
@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final CommentMapper commentMapper;

    /**
     * Конструктор для Dependency Injection.
     *
     * @param commentRepository репозиторий комментариев
     * @param adRepository репозиторий объявлений
     * @param commentMapper маппер Comment → DTO
     */
    public CommentService(CommentRepository commentRepository, AdRepository adRepository, CommentMapper commentMapper) {
        this.commentRepository = commentRepository;
        this.adRepository = adRepository;
        this.commentMapper = commentMapper;
    }

    /**
     * Возвращает список комментариев к объявлению.
     *
     * @param adId ID объявления
     * @return список комментариев с общим количеством
     */
    @PreAuthorize("permitAll()")
    public CommentsResponse getComments(Integer adId) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Ad not found"));

        List<Comment> comments = commentRepository.findByAd(ad);
        List<CommentResponse> commentResponses = comments.stream()
                .map(commentMapper::toResponse)
                .toList();

        CommentsResponse response = new CommentsResponse();
        response.setCount((int) commentRepository.countByAd(ad));
        response.setResults(commentResponses);
        return response;
    }

    /**
     * Добавляет комментарий к объявлению авторизованным пользователем.
     *
     * @param adId ID объявления
     * @param request DTO с текстом комментария
     * @param author текущий пользователь
     * @return созданный комментарий
     * @throws RuntimeException если объявление не найдено
     */
    @PreAuthorize("isAuthenticated()")
    public CommentResponse addComment(Integer adId, CreateOrUpdateCommentRequest request, User author) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Ad not found"));

        Comment comment = new Comment();
        comment.setAuthor(author);
        comment.setAd(ad);
        comment.setText(request.getText());
        comment.setCreatedAt(LocalDateTime.now());

        Comment saved = commentRepository.save(comment);
        return commentMapper.toResponse(saved);
    }

    /**
     * Удаляет комментарий, если пользователь является автором.
     *
     * @param adId ID объявления
     * @param commentId ID комментария
     * @param author текущий пользователь
     * @throws AccessDeniedException если пользователь не является автором
     * @throws RuntimeException если комментарий или объявление не найдены
     */
    @PreAuthorize("isAuthenticated()")
    public void deleteComment(Integer adId, Integer commentId, User author) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getAd().getPk().equals(adId)) {
            throw new RuntimeException("Comment does not belong to this ad");
        }

        if (!comment.getAuthor().getId().equals(author.getId())) {
            throw new AccessDeniedException("You can only delete your own comments");
        }

        commentRepository.delete(comment);
    }

    /**
     * Обновляет комментарий, если пользователь является автором.
     *
     * @param adId ID объявления
     * @param commentId ID комментария
     * @param request DTO с обновлённым текстом
     * @param author текущий пользователь
     * @return обновлённый комментарий
     * @throws AccessDeniedException если пользователь не является автором
     * @throws RuntimeException если комментарий или объявление не найдены
     */
    @PreAuthorize("isAuthenticated()")
    public CommentResponse updateComment(Integer adId, Integer commentId, CreateOrUpdateCommentRequest request, User author) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getAd().getPk().equals(adId)) {
            throw new RuntimeException("Comment does not belong to this ad");
        }

        if (!comment.getAuthor().getId().equals(author.getId())) {
            throw new AccessDeniedException("You can only update your own comments");
        }

        if (request.getText() != null) {
            comment.setText(request.getText());
        }

        Comment saved = commentRepository.save(comment);
        return commentMapper.toResponse(saved);
    }
}
