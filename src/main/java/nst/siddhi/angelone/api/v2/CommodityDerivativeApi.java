package nst.siddhi.angelone.api.v2;

import com.fasterxml.jackson.databind.ObjectMapper;
import nst.siddhi.angelone.domain.commodity.*;
import nst.siddhi.angelone.domain.index.MCX;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

@Service
public class CommodityDerivativeApi {

    private static final Logger log = LoggerFactory.getLogger(CommodityDerivativeApi.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient client;

    @Value("${commodity.api.user-agent:Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36}")
    private String USER_AGENT;

    @Value("${commodity.api.timeout:8000}")
    private int TIMEOUT;

    // API URLs
    private static final String MCX_URL = "https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/multi-commodity-exchange-of-india-ltd";
    private static final String GOLD_URL = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_gold?exchange=MCX";
    private static final String GOLD_MINI_URL = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_goldm?exchange=MCX";
    private static final String CRUDE_OIL_URL = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_crudeoil?exchange=MCX";
    private static final String CRUDE_OIL_MINI_URL = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_crudeoilm?exchange=MCX";
    private static final String NAT_GAS_URL = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_naturalgas?exchange=MCX";
    private static final String NAT_GAS_MINI_URL = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_natgasmini?exchange=MCX";

    public CommodityDerivativeApi() {
        this.client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofMillis(5000))
                .build();
    }

    /**
     * Generic method to fetch commodity option chain data
     */
    private <T> Optional<T> fetchOptionChainData(String url, Class<T> responseType, String commodityName) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofMillis(TIMEOUT))
                    .header("Accept", "application/json")
                    .header("User-Agent", USER_AGENT)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("Commodity API failed for {} with HTTP code: {}", commodityName, response.statusCode());
                return Optional.empty();
            }

            String body = response.body();
            if (body != null && !body.isEmpty()) {
                T result = objectMapper.readValue(body, responseType);
                return Optional.of(result);
            }

        } catch (Exception e) {
            log.error("Commodity API call failed for {}: {}", commodityName, e.getMessage());
        }
        return Optional.empty();
    }

    public Optional<MCX> getMCX() {
        return fetchOptionChainData(MCX_URL, MCX.class, "MCX");
    }

    public Optional<Gold> getGold() {
        return fetchOptionChainData(GOLD_URL, Gold.class, "Gold");
    }

    public Optional<GoldMini> getGoldMini() {
        return fetchOptionChainData(GOLD_MINI_URL, GoldMini.class, "Gold Mini");
    }

    public Optional<CrudeOil> getCrudeOil() {
        return fetchOptionChainData(CRUDE_OIL_URL, CrudeOil.class, "Crude Oil");
    }

    public Optional<CrudeOilMini> getCrudeOilMini() {
        return fetchOptionChainData(CRUDE_OIL_MINI_URL, CrudeOilMini.class, "Crude Oil Mini");
    }

    public Optional<NatGas> getNatGas() {
        return fetchOptionChainData(NAT_GAS_URL, NatGas.class, "Natural Gas");
    }

    public Optional<NatGasMini> getNatGasMini() {
        return fetchOptionChainData(NAT_GAS_MINI_URL, NatGasMini.class, "Natural Gas Mini");
    }
}
