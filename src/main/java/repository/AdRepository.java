
package repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import entity.Ad;
import entity.User;

import java.util.List;

/**
 * Репозиторий Spring Data JPA для работы с объявлениями.
 *
 * @author Diplom Application
 * @version 1.0
 */
@Repository
public interface AdRepository extends JpaRepository<Ad, Integer> {

    List<Ad> findByAuthor(User author);
}
