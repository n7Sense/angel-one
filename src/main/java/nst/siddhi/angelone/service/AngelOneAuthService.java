package nst.siddhi.angelone.service;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.config.AngelOneProperties;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AngelOneAuthService {

    private final TokenManagerService tokenManager;
    private final AngelOneProperties properties;

    public AngelOneAuthService(TokenManagerService tokenManager,
                               AngelOneProperties properties) {
        this.tokenManager = tokenManager;
        this.properties = properties;
    }

    /**
     * Login - delegates to TokenManagerService
     */
    public boolean login() {
        try {
            String token = tokenManager.getValidToken();
            return token != null && !token.isEmpty();
        } catch (Exception e) {
            log.error("Login failed", e);
            return false;
        }
    }

    /**
     * Get JWT token
     */
    public String getJwtToken() {
        return tokenManager.getValidToken();
    }

    /**
     * Get refresh token
     */
    public String getRefreshToken() {
        return tokenManager.getRefreshToken();
    }

    /**
     * Get feed token
     */
    public String getFeedToken() {
        return tokenManager.getFeedToken();
    }

    /**
     * Check if logged in
     */
    public boolean isLoggedIn() {
        try {
            String token = tokenManager.getValidToken();
            return token != null && !token.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Logout
     */
    public boolean logout() {
        try {
            tokenManager.logout();
            return true;
        } catch (Exception e) {
            log.error("Logout failed", e);
            return false;
        }
    }
}