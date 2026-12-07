package my.com.heitech.health_app_raj.repository;

import my.com.heitech.health_app_raj.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByFullnameContainingIgnoreCase(String fullname);

    boolean existsByEmail(String email);
}
