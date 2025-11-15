package nst.siddhi.angelone.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import nst.siddhi.angelone.domain.index.*;
import nst.siddhi.angelone.domain.index.MCX;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;


@Service
public class LegacyDerivativeIndexApiUtility {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Nifty50 getNifty50() {
        String output = "";
        Nifty50 nifty50 = null;
        try {
            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/nifty");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : Nifty 50 : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    nifty50 = objectMapper.readValue(output, Nifty50.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : Nifty50 : Failed : " + e.getMessage());
        }
        return nifty50;
    }

    public BankNifty getBankNifty() {
        String output = "";
        BankNifty bankNifty = null;
        try {
            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/nifty-bank");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : BankNifty : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    bankNifty = objectMapper.readValue(output, BankNifty.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : BankNifty : Failed : " + e.getMessage());
        }
        return bankNifty;
    }

    public FinNifty getFinNifty() {
        String output = "";
        FinNifty finNifty = null;
        try {
            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/nifty-financial-services");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : FinNifty : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    finNifty = objectMapper.readValue(output, FinNifty.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : FinNifty : Failed : " + e.getMessage());
        }
        return finNifty;
    }

    public MidCap getMidCap() {
        String output = "";
        MidCap midCap = null;
        try {
            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/nifty-midcap-select");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : MidCap : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    midCap = objectMapper.readValue(output, MidCap.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : MidCap : Failed : " + e.getMessage());
        }
        return midCap;
    }

    public BSE getBSE() {
        String output = "";
        BSE bse = null;
        try {
            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/sp-bse-sensex");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : BSE : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    bse = objectMapper.readValue(output, BSE.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : BSE : Failed : " + e.getMessage());
        }
        return bse;
    }

    public MCX getMCX() {
        String output = "";
        MCX mcx = null;
        try {
            URL url = new URL("https://groww.in/v1/api/option_chain_service/v1/option_chain/derivatives/multi-commodity-exchange-of-india-ltd");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "keep-alive");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36");

            if (connection.getResponseCode() != 200) {
                System.out.println("LegacyDerivativeApiUtility : MCX : Failed : HTTP Error code : " + connection.getResponseCode());
            } else {
                InputStreamReader in = new InputStreamReader(connection.getInputStream());
                BufferedReader br = new BufferedReader(in);
                while ((output = br.readLine()) != null) {
                    mcx = objectMapper.readValue(output, MCX.class);
                }
            }
        } catch (Exception e) {
            System.out.println("LegacyDerivativeApiUtility : MCX : Failed : " + e.getMessage());
        }
        return mcx;
    }

}


