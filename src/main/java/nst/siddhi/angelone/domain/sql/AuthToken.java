package nst.siddhi.angelone.domain.sql;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "auth_tokens")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2000)
    private String jwtToken;

    @Column(length = 2000)
    private String refreshToken;

    @Column(length = 2000)
    private String feedToken;

    @Column(nullable = false)
    private LocalDateTime expiryTime;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private String provider = "ANGELONE";

    @Column(nullable = false)
    private boolean active = true;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Check if token is still valid (not expired)
     */
    public boolean isValid() {
        return active && expiryTime.isAfter(LocalDateTime.now());
    }

    /**
     * Check if token will expire soon (within 1 hour)
     */
    public boolean isExpiringSoon() {
        return expiryTime.isBefore(LocalDateTime.now().plusHours(1));
    }
}
