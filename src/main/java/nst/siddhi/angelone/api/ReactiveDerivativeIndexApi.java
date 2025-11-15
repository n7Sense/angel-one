package nst.siddhi.angelone.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import nst.siddhi.angelone.domain.index.*;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class ReactiveDerivativeIndexApi {


    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WebClient webClient;

    // WebClient.Builder inject किया
    public ReactiveDerivativeIndexApi(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    private <T> T fetchSync(String url, Class<T> clazz, String apiName) {
        try {
            return webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .flatMap(resp -> {
                        try {
                            T obj = objectMapper.readValue(resp, clazz);
                            return Mono.just(obj);
                        } catch (Exception e) {
                            System.out.println("Parsing failed for " + apiName + " : " + e.getMessage());
                            try {
                                return Mono.just(clazz.getDeclaredConstructor().newInstance());
                            } catch (Exception ex) {
                                ex.printStackTrace();
                                return Mono.empty();
                            }
                        }
                    })
                    .onErrorResume(e -> {
                        System.out.println(apiName + " : Failed : " + e.getMessage());
                        try {
                            return Mono.just(clazz.getDeclaredConstructor().newInstance());
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            return Mono.empty();
                        }
                    })
                    .block();
        } catch (Exception e) {
            System.out.println(apiName + " : Exception : " + e.getMessage());
            try {
                return clazz.getDeclaredConstructor().newInstance();
            } catch (Exception ex) {
                ex.printStackTrace();
                return null;
            }
        }
    }

    public Nifty50 getNifty50() {
        return fetchSync("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/nifty", Nifty50.class, "Nifty50");
    }

    public BankNifty getBankNifty() {
        return fetchSync("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/nifty-bank", BankNifty.class, "BankNifty");
    }

    public FinNifty getFinNifty() {
        return fetchSync("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/nifty-financial-services", FinNifty.class, "FinNifty");
    }

    public MidCap getMidCap() {
        return fetchSync("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/nifty-midcap-select", MidCap.class, "MidCap");
    }

    public BSE getBSE() {
        return fetchSync("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/sp-bse-sensex", BSE.class, "BSE");
    }

    public Next50 getNext50() {
        return fetchSync("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/nifty-next", Next50.class, "Next50");
    }
}
