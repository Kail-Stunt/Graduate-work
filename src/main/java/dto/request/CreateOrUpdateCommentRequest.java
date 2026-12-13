
package dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO для создания или обновления комментария.
 *
 * @author Diplom Application
 * @version 1.0
 */
public class CreateOrUpdateCommentRequest {

    @NotBlank
    @Size(min = 8, max = 64)
    private String text;

    public CreateOrUpdateCommentRequest() {}

    public CreateOrUpdateCommentRequest(String text) {
        this.text = text;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}
