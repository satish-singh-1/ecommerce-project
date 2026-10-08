package e_commerce.com.auth.entity;

import e_commerce.com.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Stores refresh tokens in the database for secure token rotation.
 * A refresh token is a long-lived, opaque token used to obtain new JWT access tokens.
 */
@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The random token string stored in DB and sent to client */
    @Column(nullable = false, unique = true)
    private String token;

    /** The user this refresh token belongs to */
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    /** When this token expires (7 days by default) */
    @Column(nullable = false)
    private Instant expiryDate;

    public boolean isExpired() {
        return Instant.now().isAfter(this.expiryDate);
    }
}
