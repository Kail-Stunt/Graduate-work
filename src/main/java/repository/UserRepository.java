
package repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import entity.User;

import java.util.Optional;

/**
 * Репозиторий Spring Data JPA для работы с пользователями.
 *
 * @author Diplom Application
 * @version 1.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsername(String username);
}
