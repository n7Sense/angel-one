package nst.siddhi.angelone.api.v2;


import com.fasterxml.jackson.databind.ObjectMapper;
import nst.siddhi.angelone.domain.equity.*;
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
public class EquityDerivativeApi {

    private static final Logger log = LoggerFactory.getLogger(EquityDerivativeApi.class);


    private final ObjectMapper objectMapper = new ObjectMapper();

    private final HttpClient client;

    @Value("${equity.api.base-url}")
    private String BASE_URL;

    @Value("${equity.api.user-agent}")
    private String USER_AGENT;

    @Value("${equity.api.timeout}")
    private int TIMEOUT;

    // Constructor → single HttpClient instance for reuse
    public EquityDerivativeApi() {
        this.client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofMillis(5000))
                .build();
    }

    // ------------------- Generic method -------------------
    private <T> Optional<T> fetchOptionChainData(String stockSlug, Class<T> responseType, String stockName) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + stockSlug))
                    .timeout(Duration.ofMillis(TIMEOUT))
                    .header("Accept", "application/json")
                    .header("User-Agent", USER_AGENT)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("API failed for {} (slug: {}) with HTTP code: {}", stockName, stockSlug, response.statusCode());
                return Optional.empty();
            }

            String body = response.body();
            if (body != null && !body.isEmpty()) {
                T result = objectMapper.readValue(body, responseType);
                return Optional.of(result);
            }

        } catch (Exception e) {
            log.error("API call failed for {} (slug: {})", stockName, stockSlug, e);
        }
        return Optional.empty();
    }


    public Optional<Reliance> getReliance() {
        return fetchOptionChainData("reliance-industries-ltd", Reliance.class, "Reliance");
    }

    public Optional<HDFC> getHDFC() {
        return fetchOptionChainData("hdfc-bank-ltd", HDFC.class, "HDFC");
    }

    public Optional<Airtel> getAirtel() {
        return fetchOptionChainData("bharti-airtel-ltd", Airtel.class, "Airtel");
    }

    public Optional<ICICI> getICICI() {
        return fetchOptionChainData("icici-bank-ltd", ICICI.class, "ICICI");
    }

    public Optional<Infosys> getInfosys() {
        return fetchOptionChainData("infosys-ltd", Infosys.class, "Infosys");
    }

    public Optional<TCS> getTCS() {
        return fetchOptionChainData("tata-consultancy-services-ltd", TCS.class, "TCS");
    }

    public Optional<SBI> getSBI() {
        return fetchOptionChainData("state-bank-of-india", SBI.class, "SBI");
    }

    public Optional<Bajaj> getBajaj() {
        return fetchOptionChainData("bajaj-finance-ltd", Bajaj.class, "Bajaj");
    }
}