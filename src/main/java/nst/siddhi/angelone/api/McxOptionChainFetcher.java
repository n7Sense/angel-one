package nst.siddhi.angelone.api;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;


public class McxOptionChainFetcher {

    private String naturalGasMini = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_natgasmini?exchange=MCX";
    private String naturalGas = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_naturalgas?exchange=MCX";
    private String goldMini = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_goldm?exchange=MCX";
    private String gold = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_gold?exchange=MCX";
    private String crudeOil = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_crudeoil?exchange=MCX";
    private String crudeOilMini = "https://groww.in/v1/api/commodity_fo/commodity/option_chain_service/v1/option_chain/derivatives/mcx_crudeoilm?exchange=MCX";
    private String mcx = "https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/multi-commodity-exchange-of-india-ltd";

    public static void mainR(String[] args) {
        try {
            String urlStr = "https://www.mcxindia.com/backpage.aspx/GetOptionChain";
            URL url = new URL(urlStr);
            HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();

            // 🌐 Request Method
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);

            // ✅ Required Headers
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Origin", "https://www.mcxindia.com");
            connection.setRequestProperty("Referer", "https://www.mcxindia.com/market-data/option-chain");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/138.0.0.0 Safari/537.36");
            connection.setRequestProperty("X-Requested-With", "XMLHttpRequest");

            // 🍪 Session Cookie (जो आपने भेजा था, वो same रखना)
            connection.setRequestProperty("Cookie", "ASP.NET_SessionId=5bh3i2teksrtfhoghe40enoy; _gid=GA1.2.2000983955.1753937772; device-source=https://www.mcxindia.com/; device-referrer=https://www.google.com/; _gat_gtag_UA_121835541_1=1; _ga_8BQ43G0902=GS2.1.s1753937771$o1$g1$t1753937884$j25$l0$h0; _ga=GA1.1.344386788.1753937772");

            // 📦 Payload (Body)
            String jsonInputString = "{\"Commodity\":\"CRUDEOIL\",\"Expiry\":\"14AUG2025\"}";

            // 📨 Write JSON to output stream
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInputString.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // 📥 Read the response
            int code = connection.getResponseCode();
            System.out.println("HTTP Response Code: " + code);

            BufferedReader br = new BufferedReader(new InputStreamReader(
                    connection.getInputStream(), "utf-8"
            ));

            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }

            System.out.println("Response from MCX:");
            System.out.println(response.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
