package nst.siddhi.angelone.service;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.config.AngelOneProperties;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

@Service
@Slf4j
public class BalanceService {

    private final WebClient webClient;
    private final AngelOneProperties properties;
    private final TokenManagerService tokenManager;

    // Cache balance for 30 seconds to avoid excessive API calls
    private volatile BigDecimal cachedBalance;
    private volatile long cacheTimestamp = 0;
    private static final long CACHE_DURATION_MS = 30000; // 30 seconds

    public BalanceService(WebClient webClient,
                          AngelOneProperties properties,
                          TokenManagerService tokenManager) {
        this.webClient = webClient;
        this.properties = properties;
        this.tokenManager = tokenManager;
    }

    /**
     * Get available balance (with caching)
     */
    public BigDecimal getAvailableBalance() {
        // Check cache first
        if (isCacheValid()) {
            log.debug("Using cached balance: {}", cachedBalance);
            return cachedBalance;
        }

        return fetchBalanceFromAPI();
    }

    /**
     * Check if balance is sufficient for order
     */
    public boolean hasSufficientBalance(BigDecimal requiredAmount) {
        BigDecimal available = getAvailableBalance();

        if (available == null) {
            log.warn("Could not fetch balance. Rejecting order for safety.");
            return false;
        }

        log.info("Balance Check: Available=₹{}, Required=₹{}",
                available, requiredAmount);

        return available.compareTo(requiredAmount) >= 0;
    }

    /**
     * Fetch balance from AngelOne RMS API
     */
    private BigDecimal fetchBalanceFromAPI() {
        try {
            String token = tokenManager.getValidToken();

            log.debug("Fetching balance from RMS API...");

            String response = webClient.get()
                    .uri("/rest/secure/angelbroking/user/v1/getRMS")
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

            if (response == null) {
                log.error("Empty response from RMS API");
                return null;
            }

            JSONObject jsonResponse = new JSONObject(response);

            if (!"true".equalsIgnoreCase(jsonResponse.optString("status"))) {
                log.error("RMS API error: {}", jsonResponse.optString("message"));
                return null;
            }

            JSONObject data = jsonResponse.optJSONObject("data");
            if (data == null) {
                log.error("No data in RMS response");
                return null;
            }

            // Get available cash
            BigDecimal availableBalance = data.optBigDecimal("availablecash", BigDecimal.ZERO);

            // Update cache
            cachedBalance = availableBalance;
            cacheTimestamp = System.currentTimeMillis();

            log.info("Available Balance: ₹{}", availableBalance);
            return availableBalance;

        } catch (Exception e) {
            log.error("Error fetching balance from API", e);
            return null;
        }
    }

    /**
     * Check if cache is still valid
     */
    private boolean isCacheValid() {
        return cachedBalance != null &&
                (System.currentTimeMillis() - cacheTimestamp) < CACHE_DURATION_MS;
    }

    /**
     * Invalidate cache (call after order placement)
     */
    public void invalidateCache() {
        cachedBalance = null;
        cacheTimestamp = 0;
        log.debug("Balance cache invalidated");
    }

    /**
     * Get detailed margin info
     */
    public MarginInfo getMarginInfo() {
        try {
            String token = tokenManager.getValidToken();

            String response = webClient.get()
                    .uri("/rest/secure/angelbroking/user/v1/getRMS")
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

            if (response == null) return null;

            JSONObject jsonResponse = new JSONObject(response);
            if (!"true".equalsIgnoreCase(jsonResponse.optString("status"))) {
                return null;
            }

            JSONObject data = jsonResponse.optJSONObject("data");
            if (data == null) return null;

            MarginInfo info = new MarginInfo();
            info.availableCash = data.optBigDecimal("availablecash", BigDecimal.ZERO);
            info.totalCollateral = data.optBigDecimal("collateral", BigDecimal.ZERO);
            info.usedMargin = data.optBigDecimal("m2munrealized", BigDecimal.ZERO);
            info.netBalance = data.optBigDecimal("net", BigDecimal.ZERO);

            return info;

        } catch (Exception e) {
            log.error("Error fetching margin info", e);
            return null;
        }
    }

    /**
     * DTO for margin information
     */
    public static class MarginInfo {
        public BigDecimal availableCash;
        public BigDecimal totalCollateral;
        public BigDecimal usedMargin;
        public BigDecimal netBalance;

        @Override
        public String toString() {
            return String.format(
                    "MarginInfo{availableCash=%.2f, collateral=%.2f, used=%.2f, net=%.2f}",
                    availableCash, totalCollateral, usedMargin, netBalance
            );
        }
    }
}
