package nst.siddhi.angelone.service;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.config.AngelOneProperties;
import nst.siddhi.angelone.domain.sql.AuthToken;
import nst.siddhi.angelone.dto.LoginRequest;
import nst.siddhi.angelone.dto.LoginResponse;
import nst.siddhi.angelone.repository.AuthTokenRepository;
import nst.siddhi.angelone.util.TOTPUtil;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Slf4j
public class TokenManagerService {

    private final WebClient webClient;
    private final AngelOneProperties properties;
    private final AuthTokenRepository tokenRepository;

    // In-memory cache for quick access
    private volatile String cachedJwtToken;
    private volatile LocalDateTime cachedExpiry;

    public TokenManagerService(WebClient webClient,
                               AngelOneProperties properties,
                               AuthTokenRepository tokenRepository) {
        this.webClient = webClient;
        this.properties = properties;
        this.tokenRepository = tokenRepository;
    }

    /**
     * Get valid JWT token - with real validation via API call
     */
    public String getValidToken() {
        // Step 1: Check in-memory cache
        if (isTokenValid(cachedJwtToken, cachedExpiry)) {
            log.debug("Using cached JWT token");
            return cachedJwtToken;
        }

        // Step 2: Check database
        Optional<AuthToken> dbToken = tokenRepository.findValidToken();
        if (dbToken.isPresent() && dbToken.get().isValid()) {
            log.info("Found JWT token in database - validating with API...");
            AuthToken token = dbToken.get();

            // IMPORTANT: Validate token by making actual API call
            if (validateTokenWithAPI(token.getJwtToken())) {
                log.info("✅ Token validated successfully via API");
                cachedJwtToken = token.getJwtToken();
                cachedExpiry = token.getExpiryTime();
                return cachedJwtToken;
            } else {
                log.warn("⚠️ Token from DB is invalid/expired - marking as inactive");
                invalidateToken(token);
            }
        }

        // Step 3: Generate new token
        log.info("No valid token found. Generating new token...");
        return generateAndSaveToken();
    }

    /**
     * Validate token by making actual API call to profile endpoint
     * Returns true if token is valid, false otherwise
     */
    private boolean validateTokenWithAPI(String token) {
        try {
            log.debug("Validating token with Profile API...");

            String response = webClient.get()
                    .uri(properties.getApi().getProfile())
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("X-UserType", "USER")
                    .header("X-SourceID", "WEB")
                    .header("X-ClientLocalIP", "192.168.1.1")
                    .header("X-ClientPublicIP", "106.193.147.98")
                    .header("X-MACAddress", "fe80::216e:6507:4b90:3719")
                    .header("X-PrivateKey", properties.getApi().getKey())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // If we get a response, token is valid
            if (response != null && response.contains("\"status\":true")) {
                log.debug("Token validation successful");
                return true;
            }

            log.warn("Token validation failed - invalid response");
            return false;

        } catch (WebClientResponseException.Unauthorized e) {
            log.warn("Token validation failed - 401 Unauthorized");
            return false;
        } catch (WebClientResponseException.Forbidden e) {
            log.warn("Token validation failed - 403 Forbidden");
            return false;
        } catch (WebClientResponseException e) {
            log.warn("Token validation failed - HTTP {}: {}",
                    e.getStatusCode(), e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("Error validating token", e);
            return false;
        }
    }

    /**
     * Invalidate token in database
     */
    @Transactional
    protected void invalidateToken(AuthToken token) {
        token.setActive(false);
        tokenRepository.save(token);
        log.info("Token marked as inactive in database");

        // Clear cache
        cachedJwtToken = null;
        cachedExpiry = null;
    }

    /**
     * Check if token is valid (time-based check only)
     */
    private boolean isTokenValid(String token, LocalDateTime expiry) {
        return token != null && expiry != null && expiry.isAfter(LocalDateTime.now());
    }

    /**
     * Generate new token by logging in to AngelOne
     */
    @Transactional
    protected synchronized String generateAndSaveToken() {
        try {
            log.info("🔐 Logging into AngelOne to generate new JWT token...");

            // Generate TOTP
            String totp = TOTPUtil.generateTOTPV2(properties.getTotp().getSecret());

            // Create login request
            LoginRequest loginRequest = new LoginRequest();
            loginRequest.setClientcode(properties.getClientCode());
            loginRequest.setPassword(properties.getPassword());
            loginRequest.setTotp(totp);

            // Call login API
            LoginResponse response = webClient.post()
                    .uri(properties.getApi().getLogin())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("X-UserType", "USER")
                    .header("X-SourceID", "WEB")
                    .header("X-ClientLocalIP", "192.168.1.1")
                    .header("X-ClientPublicIP", "106.193.147.98")
                    .header("X-MACAddress", "fe80::216e:6507:4b90:3719")
                    .header("X-PrivateKey", properties.getApi().getKey())
                    .bodyValue(loginRequest)
                    .retrieve()
                    .bodyToMono(LoginResponse.class)
                    .block();

            if (response == null || !"true".equalsIgnoreCase(response.getStatus())) {
                throw new RuntimeException("Login failed: " +
                        (response != null ? response.getMessage() : "No response"));
            }

            // Extract tokens
            String jwtToken = response.getData().getJwtToken();
            String refreshToken = response.getData().getRefreshToken();
            String feedToken = response.getData().getFeedToken();

            // Token valid for 24 hours
            LocalDateTime expiryTime = LocalDateTime.now().plusHours(24);

            // Deactivate ALL old tokens
            tokenRepository.deactivateAllTokens();
            log.info("Deactivated all old tokens");

            // Save new token
            AuthToken authToken = new AuthToken();
            authToken.setJwtToken(jwtToken);
            authToken.setRefreshToken(refreshToken);
            authToken.setFeedToken(feedToken);
            authToken.setExpiryTime(expiryTime);
            authToken.setProvider("ANGELONE");
            authToken.setActive(true);

            tokenRepository.save(authToken);

            // Update cache
            cachedJwtToken = jwtToken;
            cachedExpiry = expiryTime;

            log.info("✅ New JWT token generated and saved. Expires at: {}", expiryTime);
            return jwtToken;

        } catch (Exception e) {
            log.error("❌ Failed to generate new token", e);
            throw new RuntimeException("Token generation failed: " + e.getMessage(), e);
        }
    }

    /**
     * Refresh token before expiry (scheduled task)
     * Runs every hour
     */
    @Scheduled(fixedRate = 3600000) // 1 hour = 3600000 ms
    @Transactional
    public void refreshTokenIfNeeded() {
        try {
            Optional<AuthToken> tokenOpt = tokenRepository.findValidToken();

            if (tokenOpt.isEmpty()) {
                log.info("No valid token found in DB. Generating new one...");
                generateAndSaveToken();
                return;
            }

            AuthToken token = tokenOpt.get();

            // Validate token with API
            if (!validateTokenWithAPI(token.getJwtToken())) {
                log.info("Token validation failed. Generating new token...");
                invalidateToken(token);
                generateAndSaveToken();
                return;
            }

            // Refresh if expiring soon (within 2 hours)
            if (token.getExpiryTime().isBefore(LocalDateTime.now().plusHours(2))) {
                log.info("Token expiring soon. Refreshing...");
                invalidateToken(token);
                generateAndSaveToken();
            } else {
                log.debug("Token still valid until: {}", token.getExpiryTime());
            }

        } catch (Exception e) {
            log.error("Error in scheduled token refresh", e);
        }
    }

    /**
     * Get refresh token
     */
    public String getRefreshToken() {
        return tokenRepository.findValidToken()
                .map(AuthToken::getRefreshToken)
                .orElse(null);
    }

    /**
     * Get feed token
     */
    public String getFeedToken() {
        return tokenRepository.findValidToken()
                .map(AuthToken::getFeedToken)
                .orElse(null);
    }

    /**
     * Force logout and invalidate token
     */
    @Transactional
    public void logout() {
        try {
            String token = cachedJwtToken != null ? cachedJwtToken : getValidToken();

            if (token != null) {
                // Call logout API
                webClient.post()
                        .uri(properties.getApi().getLogout())
                        .header("Authorization", "Bearer " + token)
                        .header("Content-Type", "application/json")
                        .header("Accept", "application/json")
                        .header("X-UserType", "USER")
                        .header("X-SourceID", "WEB")
                        .header("X-ClientLocalIP", "192.168.1.1")
                        .header("X-ClientPublicIP", "106.193.147.98")
                        .header("X-MACAddress", "fe80::216e:6507:4b90:3719")
                        .header("X-PrivateKey", properties.getApi().getKey())
                        .bodyValue("{\"clientcode\":\"" + properties.getClientCode() + "\"}")
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
            }

            // Deactivate in DB
            tokenRepository.deactivateAllTokens();

            // Clear cache
            cachedJwtToken = null;
            cachedExpiry = null;

            log.info("✅ Logged out and all tokens invalidated");

        } catch (Exception e) {
            log.error("Error during logout", e);
        }
    }
}
