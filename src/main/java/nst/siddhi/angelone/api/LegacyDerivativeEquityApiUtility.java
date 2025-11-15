package nst.siddhi.angelone.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import nst.siddhi.angelone.domain.equity.*;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;


@Service
public class LegacyDerivativeEquityApiUtility {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Reliance getReliance() {
        String output = "";
        Reliance reliance = null;
        try {
            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/reliance-industries-ltd");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : Reliance : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    reliance = objectMapper.readValue(output, Reliance.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : Reliance : Failed : " + e.getMessage());
        }
        return reliance;
    }

    public HDFC getHDFC() {
        String output = "";
        HDFC hdfc = null;
        try {
            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/hdfc-bank-ltd");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : HDFC : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    hdfc = objectMapper.readValue(output, HDFC.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : HDFC : Failed : " + e.getMessage());
        }
        return hdfc;
    }

    public Airtel getAirtel() {
        String output = "";
        Airtel airtel = null;
        try {
            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/bharti-airtel-ltd");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : Airtel : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    airtel = objectMapper.readValue(output, Airtel.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : Airtel : Failed : " + e.getMessage());
        }
        return airtel;
    }

    public ICICI getICICI() {
        String output = "";
        ICICI icici = null;
        try {
            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/icici-bank-ltd");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : ICICI : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    icici = objectMapper.readValue(output, ICICI.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : ICICI : Failed : " + e.getMessage());
        }
        return icici;
    }

    public Infosys getInfosys() {

        String output = "";
        Infosys infosys = null;
        try {
            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/infosys-ltd");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : Infosys : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    infosys = objectMapper.readValue(output, Infosys.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : Infosys : Failed : " + e.getMessage());
        }
        return infosys;
    }

    public TCS getTCS() {

        String output = "";
        TCS tcs = null;
        try {

            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/tata-consultancy-services-ltd");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : TCS : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    tcs = objectMapper.readValue(output, TCS.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : TCS : Failed : " + e.getMessage());
        }
        return tcs;
    }

    public SBI getSBI() {

        String output = "";
        SBI sbi = null;
        try {

            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/state-bank-of-india");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : SBI : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    sbi = objectMapper.readValue(output, SBI.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : SBI : Failed : " + e.getMessage());
        }
        return sbi;
    }

    public Bajaj getBajaj() {

        String output = "";
        Bajaj bajaj = null;
        try {

            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/bajaj-finance-ltd");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : Bajaj : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    bajaj = objectMapper.readValue(output, Bajaj.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : Bajaj : Failed : " + e.getMessage());
        }
        return bajaj;
    }
}


