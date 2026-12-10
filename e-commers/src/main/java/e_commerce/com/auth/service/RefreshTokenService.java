package e_commerce.com.auth.service;

import e_commerce.com.auth.entity.RefreshToken;
import e_commerce.com.auth.repository.RefreshTokenRepository;
import e_commerce.com.common.exception.BadRequestException;
import e_commerce.com.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    /** Refresh token validity — 7 days by default */
    @Value("${jwt.refresh-expiration:604800000}")
    private long refreshTokenExpiration;

    /**
     * Creates a new refresh token for the given user.
     * Deletes any existing refresh token for the user first (token rotation).
     */
    @Transactional
    public RefreshToken createRefreshToken(User user) {
        // Delete existing token and flush so INSERT doesn't collide with @OneToOne unique constraint
        refreshTokenRepository.deleteByUser(user);
        refreshTokenRepository.flush();

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshTokenExpiration))
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Validates a refresh token string and returns the corresponding entity.
     * Throws BadRequestException if not found or expired.
     */
    public RefreshToken validateRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));

        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new BadRequestException("Refresh token has expired. Please log in again.");
        }

        return refreshToken;
    }

    /** Delete all refresh tokens for a user (used on logout) */
    @Transactional
    public void deleteByUser(User user) {
        refreshTokenRepository.deleteByUser(user);
    }
}
