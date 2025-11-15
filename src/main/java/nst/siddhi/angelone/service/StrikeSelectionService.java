package nst.siddhi.angelone.service;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.domain.sql.MasterContract;
import nst.siddhi.angelone.repository.MasterContractRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
@Slf4j
public class StrikeSelectionService {

    private final MarketDataService marketDataService;
    private final MasterContractRepository masterContractRepository;

    // Nifty Index symbol token for NSE
    private static final String NIFTY_INDEX_TOKEN = "99926000";
    private static final String NIFTY_INDEX_SYMBOL = "Nifty 50";
    private static final int STRIKE_GAP = 50; // Nifty strike gap is 50 points

    public StrikeSelectionService(MarketDataService marketDataService,
                                  MasterContractRepository masterContractRepository) {
        this.marketDataService = marketDataService;
        this.masterContractRepository = masterContractRepository;
    }

    /**
     * Get ATM strikes with upper and lower strikes
     * Returns 5 strikes for CALL and 5 for PUT
     */
    public HashMap<String, ArrayList<Integer>> getATMStrikes() {
        HashMap<String, ArrayList<Integer>> strikes = new HashMap<>();

        try {
            // Get current Nifty spot price
            BigDecimal niftyPrice = getCurrentNiftyPrice();

            if (niftyPrice == null) {
                log.error("Unable to fetch Nifty price, using default strikes");
                return getDefaultStrikes();
            }

            log.info("Current Nifty Price: {}", niftyPrice);

            // Calculate ATM strike (nearest 50)
            int atmStrike = roundToNearestStrike(niftyPrice.intValue(), STRIKE_GAP);
            log.info("ATM Strike: {}", atmStrike);

            // Generate CALL strikes (ATM and above)
            ArrayList<Integer> callStrikes = new ArrayList<>();
                       // ATM
            callStrikes.add(atmStrike - 100);      // ATM - 100
            callStrikes.add(atmStrike - 50);     // ATM - 50
            callStrikes.add(atmStrike);            // ATM
            callStrikes.add(atmStrike + 50);     // ATM + 50
            callStrikes.add(atmStrike + 100);     // ATM + 100

            // Generate PUT strikes (ATM and below)
            ArrayList<Integer> putStrikes = new ArrayList<>();
            putStrikes.add(atmStrike - 100);      // ATM - 100
            putStrikes.add(atmStrike - 50);     // ATM - 50
            putStrikes.add(atmStrike);          // ATM
            putStrikes.add(atmStrike + 50);     // ATM + 50
            putStrikes.add(atmStrike + 100);     // ATM + 100

            strikes.put("call", callStrikes);
            strikes.put("put", putStrikes);

            log.info("Generated CALL strikes: {}", callStrikes);
            log.info("Generated PUT strikes: {}", putStrikes);

        } catch (Exception e) {
            log.error("Error generating ATM strikes", e);
            return getDefaultStrikes();
        }

        return strikes;
    }

    /**
     * Get current Nifty 50 index price
     */
    private BigDecimal getCurrentNiftyPrice() {
        try {
            // Try to get Nifty 50 index price from NSE
            BigDecimal price = marketDataService.getLTP("NSE", NIFTY_INDEX_TOKEN, NIFTY_INDEX_SYMBOL);

            if (price != null) {
                return price;
            }

            // Alternative: Get from any Nifty option's underlying price
            log.info("Trying alternative method to get Nifty price...");

            // Get any recent Nifty option contract
            List<MasterContract> contracts = masterContractRepository
                    .findBySymbolAndInstrumentType("NIFTY", "OPTIDX");

            if (!contracts.isEmpty()) {
                MasterContract contract = contracts.get(0);
                BigDecimal optionLTP = marketDataService.getLTP(
                        contract.getExchange(),
                        contract.getToken(),
                        contract.getTradingSymbol());

                if (optionLTP != null && contract.getStrike() != null) {
                    // Approximate Nifty price from strike
                    return contract.getStrike();
                }
            }

        } catch (Exception e) {
            log.error("Error fetching Nifty price", e);
        }

        return null;
    }

    /**
     * Round price to nearest strike
     */
    private int roundToNearestStrike(int price, int gap) {
        return (int) (Math.round((double) price / gap) * gap);
    }

    /**
     * Get default strikes if price fetch fails
     */
    private HashMap<String, ArrayList<Integer>> getDefaultStrikes() {
        HashMap<String, ArrayList<Integer>> strikes = new HashMap<>();

        // Default strikes around 23500 (you can adjust this)
        ArrayList<Integer> callStrikes = new ArrayList<>();
        callStrikes.add(23500);
        callStrikes.add(23550);
        callStrikes.add(23600);
        callStrikes.add(23650);
        callStrikes.add(23700);

        ArrayList<Integer> putStrikes = new ArrayList<>();
        putStrikes.add(23500);
        putStrikes.add(23450);
        putStrikes.add(23400);
        putStrikes.add(23350);
        putStrikes.add(23300);

        strikes.put("call", callStrikes);
        strikes.put("put", putStrikes);

        log.warn("Using default strikes: CALL={}, PUT={}", callStrikes, putStrikes);

        return strikes;
    }

    /**
     * Get strikes with custom offset
     * @param lowerOffset - number of strikes below ATM
     * @param upperOffset - number of strikes above ATM
     */
    public HashMap<String, ArrayList<Integer>> getCustomStrikes(int lowerOffset, int upperOffset) {
        HashMap<String, ArrayList<Integer>> strikes = new HashMap<>();

        try {
            BigDecimal niftyPrice = getCurrentNiftyPrice();

            if (niftyPrice == null) {
                return getDefaultStrikes();
            }

            int atmStrike = roundToNearestStrike(niftyPrice.intValue(), STRIKE_GAP);

            // Generate CALL strikes
            ArrayList<Integer> callStrikes = new ArrayList<>();
            for (int i = 0; i <= upperOffset; i++) {
                callStrikes.add(atmStrike + (i * STRIKE_GAP));
            }

            // Generate PUT strikes
            ArrayList<Integer> putStrikes = new ArrayList<>();
            for (int i = 0; i <= lowerOffset; i++) {
                putStrikes.add(atmStrike - (i * STRIKE_GAP));
            }

            strikes.put("call", callStrikes);
            strikes.put("put", putStrikes);

        } catch (Exception e) {
            log.error("Error generating custom strikes", e);
            return getDefaultStrikes();
        }

        return strikes;
    }
}