package nst.siddhi.angelone.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import nst.siddhi.angelone.domain.LivePrice;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

@Service
public class LivePriceApi {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public LivePrice getNifty50() {

        String output = "";
        LivePrice nifty50 = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_indices/exchange/NSE/segment/CASH/NIFTY/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    nifty50 = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : " + e.getMessage());
        }
        return nifty50;
    }

    public LivePrice getFinNifty() {

        String output = "";
        LivePrice finNifty = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_indices/exchange/NSE/segment/CASH/FINNIFTY/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    finNifty = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : FinNifty : LivePrice : Failed : " + e.getMessage());
        }
        return finNifty;
    }

    public LivePrice getMidCap() {

        String output = "";
        LivePrice midCap = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_indices/exchange/NSE/segment/CASH/NIFTYMIDSELECT/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    midCap = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : MidCap : LivePrice : Failed : " + e.getMessage());
        }
        return midCap;
    }

    public LivePrice getBse() {

        String output = "";
        LivePrice bse = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_indices/exchange/BSE/segment/CASH/1/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    bse = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : Bse : LivePrice : Failed : " + e.getMessage());
        }
        return bse;
    }

    public LivePrice getNext50() {

        String output = "";
        LivePrice next50 = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_indices/exchange/NSE/segment/CASH/NIFTYJR/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    next50 = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : Next50 : LivePrice : Failed : " + e.getMessage());
        }
        return next50;
    }


    public LivePrice getBankNifty() {

        String output = "";
        LivePrice bankNifty = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_indices/exchange/NSE/segment/CASH/BANKNIFTY/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    bankNifty = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : " + e.getMessage());
        }
        return bankNifty;
    }

    public LivePrice getHDFC() {
        String output = "";
        LivePrice livePrice = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_prices/exchange/NSE/segment/CASH/HDFCBANK/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LivePriceApi :  : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    livePrice = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : " + e.getMessage());
        }
        return livePrice;
    }


    public LivePrice getICICI() {
        String output = "";
        LivePrice livePrice = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_prices/exchange/NSE/segment/CASH/ICICIBANK/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    livePrice = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : " + e.getMessage());
        }
        return livePrice;
    }

    public LivePrice getReliance() {

        String output = "";
        LivePrice livePrice = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_prices/exchange/NSE/segment/CASH/RELIANCE/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    livePrice = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : " + e.getMessage());
        }
        return livePrice;
    }

    public LivePrice getAirtel() {

        String output = "";
        LivePrice livePrice = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_prices/exchange/NSE/segment/CASH/BHARTIARTL/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    livePrice = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : " + e.getMessage());
        }
        return livePrice;
    }

    public LivePrice getInfosys() {

        String output = "";
        LivePrice livePrice = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_prices/exchange/NSE/segment/CASH/INFY/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    livePrice = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : " + e.getMessage());
        }
        return livePrice;
    }

    public LivePrice getMRF() {

        String output = "";
        LivePrice livePrice = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_prices/exchange/NSE/segment/CASH/MRF/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    livePrice = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : " + e.getMessage());
        }
        return livePrice;
    }

    public LivePrice getTCS() {

        String output = "";
        LivePrice livePrice = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_prices/exchange/NSE/segment/CASH/TCS/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    livePrice = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : " + e.getMessage());
        }
        return livePrice;
    }

    public LivePrice getSBI() {

        String output = "";
        LivePrice livePrice = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_prices/exchange/NSE/segment/CASH/SBIN/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    livePrice = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : " + e.getMessage());
        }
        return livePrice;
    }

    public LivePrice getBajaj() {

        String output = "";
        LivePrice livePrice = null;
        try {
            URL url = new URL("https://groww.in/v1/api/stocks_data/v1/tr_live_prices/exchange/NSE/segment/CASH/BAJFINANCE/latest");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    livePrice = objectMapper.readValue(output, LivePrice.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : LivePrice : Failed : " + e.getMessage());
        }
        return livePrice;
    }


}
