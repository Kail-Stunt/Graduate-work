package mapper;

import dto.response.CommentResponse;
import entity.Comment;
import org.springframework.stereotype.Component;

import java.time.ZoneOffset;

/**
 * Маппер для преобразования Comment-сущности в DTO-ответы.
 *
 * @author Diplom Application
 * @version 1.0
 */
@Component
public class CommentMapper {

    /**
     * Преобразует Comment в CommentResponse.
     *
     * @param comment сущность комментария
     * @return DTO с информацией о комментарии
     */
    public CommentResponse toResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setPk(comment.getPk());
        response.setAuthor(comment.getAuthor().getId());
        response.setAuthorImage(comment.getAuthor().getImage());
        response.setAuthorFirstName(comment.getAuthor().getFirstName());
        response.setCreatedAt(comment.getCreatedAt().toInstant(ZoneOffset.UTC).toEpochMilli());
        response.setText(comment.getText());
        return response;
    }
}
