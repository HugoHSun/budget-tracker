package au.edu.sydney.uni.trackerbackend.repository;

import au.edu.sydney.uni.trackerbackend.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserModel, Long> {

    // --- Lookups ---
    Optional<UserModel> findByEmail(String email);
    Optional<UserModel> findByUsername(String username);

    // Case-insensitive options (Spring will generate LOWER(...) queries)
    Optional<UserModel> findByUsernameIgnoreCase(String username);
    Optional<UserModel> findByEmailIgnoreCase(String email);

    // --- Existence checks (great for signup validation) ---
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    // --- Example of custom JPQL if you ever need it ---
    @Query("select u from UserModel u where (lower(u.username) = lower(?1) or lower(u.email) = lower(?1))")
    Optional<UserModel> findByUsernameOrEmailIgnoreCase(String usernameOrEmail);
}
