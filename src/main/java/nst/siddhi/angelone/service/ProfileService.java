package nst.siddhi.angelone.service;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.config.AngelOneProperties;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

@Service
@Slf4j
public class ProfileService {

    private final WebClient webClient;
    private final AngelOneProperties properties;
    private final TokenManagerService tokenManager;
    private final BalanceService balanceService;

    public ProfileService(WebClient webClient,
                          AngelOneProperties properties,
                          TokenManagerService tokenManager,
                          BalanceService balanceService) {
        this.webClient = webClient;
        this.properties = properties;
        this.tokenManager = tokenManager;
        this.balanceService = balanceService;
    }

    /**
     * Get complete profile with funds information
     */
    public ProfileWithFunds getProfile() {
        ProfileWithFunds profileWithFunds = new ProfileWithFunds();

        // Get profile details
        ProfileDetails profile = getProfileDetails();
        profileWithFunds.profile = profile;

        // Get funds/margins
        FundsDetails funds = getFundsDetails();
        profileWithFunds.funds = funds;

        return profileWithFunds;
    }

    /**
     * Get profile details from Angel One
     */
    private ProfileDetails getProfileDetails() {
        try {
            String token = tokenManager.getValidToken();

            log.debug("Fetching profile from Angel One...");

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

            if (response == null) {
                log.error("Empty response from profile API");
                return new ProfileDetails();
            }

            JSONObject jsonResponse = new JSONObject(response);

            if (!"true".equalsIgnoreCase(jsonResponse.optString("status"))) {
                log.error("Profile API error: {}", jsonResponse.optString("message"));
                return new ProfileDetails();
            }

            JSONObject data = jsonResponse.optJSONObject("data");
            if (data == null) {
                log.error("No data in profile response");
                return new ProfileDetails();
            }

            ProfileDetails profile = new ProfileDetails();
            profile.name = data.optString("name", "");
            profile.clientCode = data.optString("clientcode", "");
            profile.email = data.optString("email", "");
            profile.mobileNo = data.optString("mobileno", "");
            profile.broker = data.optString("broker", "ANGELONE");

            // Segments
            JSONObject exchanges = data.optJSONObject("exchanges");
            if (exchanges != null) {
                StringBuilder segments = new StringBuilder();
                if (exchanges.optBoolean("NSE", false)) segments.append("NSE ");
                if (exchanges.optBoolean("NFO", false)) segments.append("NFO ");
                if (exchanges.optBoolean("BSE", false)) segments.append("BSE ");
                if (exchanges.optBoolean("MCX", false)) segments.append("MCX ");
                profile.segments = segments.toString().trim();
            }

            // Products
            JSONObject products = data.optJSONObject("products");
            if (products != null) {
                StringBuilder prods = new StringBuilder();
                if (products.optBoolean("EQUITY", false)) prods.append("EQUITY ");
                if (products.optBoolean("COMMODITY", false)) prods.append("COMMODITY ");
                if (products.optBoolean("CURRENCY", false)) prods.append("CURRENCY ");
                profile.products = prods.toString().trim();
            }

            log.info("Profile fetched: {}", profile.name);
            return profile;

        } catch (Exception e) {
            log.error("Error fetching profile", e);
            return new ProfileDetails();
        }
    }

    /**
     * Get funds/margins details
     */
    private FundsDetails getFundsDetails() {
        try {
            BalanceService.MarginInfo marginInfo = balanceService.getMarginInfo();

            if (marginInfo == null) {
                log.warn("Could not fetch funds details");
                return new FundsDetails();
            }

            FundsDetails funds = new FundsDetails();
            funds.availableCash = marginInfo.availableCash;
            funds.totalCollateral = marginInfo.totalCollateral;
            funds.usedMargin = marginInfo.usedMargin;
            funds.netBalance = marginInfo.netBalance;

            // Calculate available margin (cash + collateral - used)
            funds.availableMargin = funds.availableCash
                    .add(funds.totalCollateral)
                    .subtract(funds.usedMargin);

            log.info("Funds fetched: Available=₹{}", funds.availableCash);
            return funds;

        } catch (Exception e) {
            log.error("Error fetching funds details", e);
            return new FundsDetails();
        }
    }

    /**
     * DTO for complete profile with funds
     */
    public static class ProfileWithFunds {
        public ProfileDetails profile;
        public FundsDetails funds;
    }

    /**
     * DTO for profile details
     */
    public static class ProfileDetails {
        public String name;
        public String clientCode;
        public String email;
        public String mobileNo;
        public String broker;
        public String segments;  // NSE, NFO, BSE, MCX
        public String products;  // EQUITY, COMMODITY, CURRENCY
    }

    /**
     * DTO for funds details
     */
    public static class FundsDetails {
        public BigDecimal availableCash = BigDecimal.ZERO;
        public BigDecimal totalCollateral = BigDecimal.ZERO;
        public BigDecimal usedMargin = BigDecimal.ZERO;
        public BigDecimal availableMargin = BigDecimal.ZERO;
        public BigDecimal netBalance = BigDecimal.ZERO;
    }
}