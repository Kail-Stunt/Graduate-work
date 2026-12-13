package controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import dto.request.CreateOrUpdateCommentRequest;
import dto.response.CommentResponse;
import dto.response.CommentsResponse;
import entity.User;
import service.CommentService;
import service.UserService;

/**
 * REST-контроллер для управления комментариями к объявлениям.
 * <p>
 * Предоставляет эндпоинты для:
 * <ul>
 *   <li>Получения списка комментариев к объявлению</li>
 *   <li>Добавления, обновления и удаления комментариев</li>
 * </ul>
 * <p>
 * Комментарии могут просматривать все пользователи,
 * но добавлять и редактировать могут только авторизованные пользователи.
 *
 * @author Diplom Application
 * @version 1.0
 */
@RestController
@RequestMapping("/ads/{adId}/comments")
public class CommentController {

    private final CommentService commentService;
    private final UserService userService;

    /**
     * Конструктор для Dependency Injection.
     *
     * @param commentService сервис для работы с комментариями
     * @param userService сервис для работы с пользователями
     */
    public CommentController(CommentService commentService, UserService userService) {
        this.commentService = commentService;
        this.userService = userService;
    }

    /**
     * Возвращает список комментариев к объявлению.
     *
     * @param adId ID объявления
     * @responseClass 200 — список комментариев
     */
    @GetMapping
    public ResponseEntity<CommentsResponse> getComments(@PathVariable Integer adId) {
        CommentsResponse response = commentService.getComments(adId);
        return ResponseEntity.ok(response);
    }

    /**
     * Добавляет комментарий к объявлению авторизованным пользователем.
     *
     * @param adId ID объявления
     * @param request DTO с текстом комментария
     * @responseClass 200 — созданный комментарий
     */
    @PostMapping
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Integer adId,
            @Valid @RequestBody CreateOrUpdateCommentRequest request) {
        User currentUser = userService.getCurrentUser();
        CommentResponse response = commentService.addComment(adId, request, currentUser);
        return ResponseEntity.ok(response);
    }

    /**
     * Удаляет комментарий текущего пользователя.
     *
     * @param adId ID объявления
     * @param commentId ID комментария
     * @responseClass 204 — комментарий успешно удалён
     * @responseClass 403 — пользователь не является автором комментария
     */
    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Integer adId,
            @PathVariable Integer commentId) {
        User currentUser = userService.getCurrentUser();
        commentService.deleteComment(adId, commentId, currentUser);
        return ResponseEntity.noContent().build();
    }

    /**
     * Обновляет комментарий текущего пользователя.
     *
     * @param adId ID объявления
     * @param commentId ID комментария
     * @param request DTO с обновлённым текстом
     * @responseClass 200 — обновлённый комментарий
     * @responseClass 403 — пользователь не является автором комментария
     */
    @PatchMapping("/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable Integer adId,
            @PathVariable Integer commentId,
            @Valid @RequestBody CreateOrUpdateCommentRequest request) {
        User currentUser = userService.getCurrentUser();
        CommentResponse response = commentService.updateComment(adId, commentId, request, currentUser);
        return ResponseEntity.ok(response);
    }
}
