package nst.siddhi.angelone.config;



import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "angelone")
@Data
public class AngelOneProperties {

    private Api api = new Api();
    private String clientCode;
    private String password;
    private Totp totp = new Totp();
    private String baseUrl;
    private Master master = new Master();

    @Data
    public static class Api {
        private String key;
        private String login;
        private String logout;
        private String profile;
        private String order;
        private String modifyOrder;
        private String cancelOrder;
        private String orderbook;
        private String tradebook;
        private String position;
        private String holdings;
        private String ltp;
        private String search;
    }

    @Data
    public static class Totp {
        private String secret;
    }

    @Data
    public static class Master {
        private Data data = new Data();

        @lombok.Data
        public static class Data {
            private String url;
        }
    }
}
