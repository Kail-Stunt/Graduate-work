
package dto.response;

/**
 * DTO для ответа с основной информацией об объявлении.
 *
 * @author Diplom Application
 * @version 1.0
 */
public class AdResponse {

    private Integer pk;
    private Integer author;
    private String image;
    private Integer price;
    private String title;

    public AdResponse() {}

    public AdResponse(Integer pk, Integer author, String image, Integer price, String title) {
        this.pk = pk;
        this.author = author;
        this.image = image;
        this.price = price;
        this.title = title;
    }

    public Integer getPk() { return pk; }
    public void setPk(Integer pk) { this.pk = pk; }

    public Integer getAuthor() { return author; }
    public void setAuthor(Integer author) { this.author = author; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
}
