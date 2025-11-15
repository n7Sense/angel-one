package nst.siddhi.angelone.repository;

import nst.siddhi.angelone.domain.sql.AuthToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface AuthTokenRepository extends JpaRepository<AuthToken, Long> {

    /**
     * Find the most recent active token
     */
    @Query("SELECT a FROM AuthToken a WHERE a.active = true AND a.provider = 'ANGELONE' " +
            "ORDER BY a.createdAt DESC")
    Optional<AuthToken> findLatestActiveToken();

    /**
     * Find valid (not expired) token
     */
    @Query("SELECT a FROM AuthToken a WHERE a.active = true AND a.provider = 'ANGELONE' " +
            "AND a.expiryTime > CURRENT_TIMESTAMP ORDER BY a.createdAt DESC")
    Optional<AuthToken> findValidToken();

    /**
     * Deactivate all tokens
     */
    @Modifying
    @Transactional
    @Query("UPDATE AuthToken a SET a.active = false WHERE a.provider = 'ANGELONE'")
    void deactivateAllTokens();
}
