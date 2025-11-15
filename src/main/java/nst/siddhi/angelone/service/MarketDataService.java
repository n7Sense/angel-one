package nst.siddhi.angelone.service;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.config.AngelOneProperties;
import nst.siddhi.angelone.dto.LTPRequest;
import nst.siddhi.angelone.dto.LTPResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

@Service
@Slf4j
public class MarketDataService {

    private final WebClient webClient;
    private final AngelOneProperties properties;
    private final AngelOneAuthService authService;

    public MarketDataService(WebClient webClient,
                             AngelOneProperties properties,
                             AngelOneAuthService authService) {
        this.webClient = webClient;
        this.properties = properties;
        this.authService = authService;
    }

    /**
     * Get Last Traded Price (LTP) for an instrument
     */
    public BigDecimal getLTP(String exchange, String symbolToken, String tradingSymbol) {
        try {
            if (!authService.isLoggedIn()) {
                authService.login();
            }

            LTPRequest request = new LTPRequest();
            request.setExchange(exchange);
            request.setSymboltoken(symbolToken);
            request.setTradingsymbol(tradingSymbol);

            LTPResponse response = webClient.post()
                    .uri(properties.getApi().getLtp())
                    .header("Authorization", "Bearer " + authService.getJwtToken())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("X-UserType", "USER")
                    .header("X-SourceID", "WEB")
                    .header("X-ClientLocalIP", "192.168.1.1")
                    .header("X-ClientPublicIP", "106.193.147.98")
                    .header("X-MACAddress", "fe80::216e:6507:4b90:3719")
                    .header("X-PrivateKey", properties.getApi().getKey())
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(LTPResponse.class)
                    .block();

            if (response != null && "true".equalsIgnoreCase(response.getStatus())) {
                return response.getData().getLtp();
            } else {
                log.error("Failed to get LTP for {}: {}", tradingSymbol,
                        response != null ? response.getMessage() : "NULL");
                return null;
            }

        } catch (Exception e) {
            log.error("Exception while getting LTP for {}", tradingSymbol, e);
            return null;
        }
    }
}
