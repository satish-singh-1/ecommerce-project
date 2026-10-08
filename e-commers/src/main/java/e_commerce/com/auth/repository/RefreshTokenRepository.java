package e_commerce.com.auth.repository;

import e_commerce.com.auth.entity.RefreshToken;
import e_commerce.com.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    /** Delete existing refresh tokens for a user before issuing a new one */
    void deleteByUser(User user);
}
