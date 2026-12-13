
package dto.response;

/**
 * DTO для ответа с информацией о комментарии.
 *
 * @author Diplom Application
 * @version 1.0
 */
public class CommentResponse {

    private Integer pk;
    private Integer author;
    private String authorImage;
    private String authorFirstName;
    private Long createdAt;
    private String text;

    public CommentResponse() {}

    public CommentResponse(Integer pk, Integer author, String authorImage, String authorFirstName, Long createdAt, String text) {
        this.pk = pk;
        this.author = author;
        this.authorImage = authorImage;
        this.authorFirstName = authorFirstName;
        this.createdAt = createdAt;
        this.text = text;
    }

    public Integer getPk() { return pk; }
    public void setPk(Integer pk) { this.pk = pk; }

    public Integer getAuthor() { return author; }
    public void setAuthor(Integer author) { this.author = author; }

    public String getAuthorImage() { return authorImage; }
    public void setAuthorImage(String authorImage) { this.authorImage = authorImage; }

    public String getAuthorFirstName() { return authorFirstName; }
    public void setAuthorFirstName(String authorFirstName) { this.authorFirstName = authorFirstName; }

    public Long getCreatedAt() { return createdAt; }
    public void setCreatedAt(Long createdAt) { this.createdAt = createdAt; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}
