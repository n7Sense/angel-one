package nst.siddhi.angelone.init;

import jakarta.annotation.PostConstruct;
import nst.siddhi.angelone.api.LegacyDerivativeEquityApiUtility;
import nst.siddhi.angelone.api.LegacyDerivativeIndexApiUtility;
import nst.siddhi.angelone.api.LivePriceApi;
import nst.siddhi.angelone.api.v2.CommodityDerivativeApi;
import nst.siddhi.angelone.domain.Oc;
import nst.siddhi.angelone.domain.Ocs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class InitOptionChain {

    @Autowired
    LegacyDerivativeIndexApiUtility derivativeIndexApiUtility;
    @Autowired
    LegacyDerivativeEquityApiUtility derivativeEquityApiUtility;
    @Autowired
    LivePriceApi livePriceApi;
    @Autowired
    CommodityDerivativeApi commodityDerivativeApi;

    private static final Logger logger = LoggerFactory.getLogger(InitOptionChain.class);

    // Map to hold live prices dynamically
    public  Map<String, Integer> livePrices = new HashMap<>();
    public  Map<String, Integer> optionIndexes = new HashMap<>();
    public  Map<String, Integer> optionSteps = new HashMap<>();
    public  Map<String, Integer> optionSize = new HashMap<>();
    public  Map<String, String> optionExpiry = new HashMap<>();
    public final Map<String, String> filterMaster = new HashMap<>();

    // Define index and equity codes
    public final Map<String, String> indexNames = Map.of(
            "NF", "Nifty 50",
            "BN", "Bank Nifty",
            "FN", "Fin Nifty",
            "MC", "Mid Cap",
            "BSE", "BSE Sensex",
            "MCX", "MCX Index"
    );

    public   final Map<String, String> equityNames = Map.of(
            "HB", "HDFC Bank",
            "IB", "ICICI Bank",
            "RI", "Reliance Industries",
            "INF", "Infosys Ltd.",
            "ATL", "Airtel",
            "TCS", "TATA Consultancy",
            "BJ", "Bajaj Finance",
            "SBI", "State Bank Of India"
    );

    // Add commodity names map
    public final Map<String, String> commodityNames = Map.of(
                "GD", "Gold",
                "GDM", "Gold Mini",
                "CL", "Crude Oil",
                "CLM", "Crude Oil Mini",
                "NG", "Natural Gas",
                "NGM", "Natural Gas Mini"
    );

    @PostConstruct
    public void init() {
        try {
            fetchLivePrices();
            fetchCommodityLivePrices();
            processOptionChains();
            processCommodityOptionChains();
            initNst();
            initNstCommodityFields();
            initFilterMaster();
        } catch (Exception e) {
            logger.error("InitOptionChain init error: ", e);
        }
    }

    // Fetch live prices for all indexes and equities
    private void fetchLivePrices() {
        // Indexes
        livePrices.put("NF", (int) livePriceApi.getNifty50().getValue());
        livePrices.put("BN", (int) livePriceApi.getBankNifty().getValue());
        livePrices.put("FN", (int) livePriceApi.getFinNifty().getValue());
        livePrices.put("MC", (int) livePriceApi.getMidCap().getValue());
        livePrices.put("BSE", (int) livePriceApi.getBse().getValue());
        commodityDerivativeApi.getMCX().ifPresent(mcx -> livePrices.put("MCX", (int) mcx.getLivePrice().getLtp()));

        // Equities
        livePrices.put("HB", (int) livePriceApi.getHDFC().getLtp());
        livePrices.put("IB", (int) livePriceApi.getICICI().getLtp());
        livePrices.put("RI", (int) livePriceApi.getReliance().getLtp());
        livePrices.put("INF", (int) livePriceApi.getInfosys().getLtp());
        livePrices.put("ATL", (int) livePriceApi.getAirtel().getLtp());
        livePrices.put("TCS", (int) livePriceApi.getTCS().getLtp());
        livePrices.put("BJ", (int) livePriceApi.getBajaj().getLtp());
        livePrices.put("SBI", (int) livePriceApi.getSBI().getLtp());
    }

    /**
     * Fetch live prices for commodities
     */
    private void fetchCommodityLivePrices() {
        try {
            // Fetch from API (you may need to create a LivePriceApi method for commodities)
            // For now, we'll fetch from option chain API itself
            commodityDerivativeApi.getGold().ifPresent(gold -> livePrices.put("GD", (int) gold.getLivePrice().getLtp()));
            commodityDerivativeApi.getGoldMini().ifPresent(goldMini -> livePrices.put("GDM", (int) goldMini.getLivePrice().getLtp()));
            commodityDerivativeApi.getCrudeOil().ifPresent(crudeOil -> livePrices.put("CL", (int) crudeOil.getLivePrice().getLtp()));
            commodityDerivativeApi.getCrudeOilMini().ifPresent(crudeOilMini -> livePrices.put("CLM", (int) crudeOilMini.getLivePrice().getLtp()));
            commodityDerivativeApi.getNatGas().ifPresent(natGas -> livePrices.put("NG", (int) natGas.getLivePrice().getLtp()));
            commodityDerivativeApi.getNatGasMini().ifPresent(natGasMini -> livePrices.put("NGM", (int) natGasMini.getLivePrice().getLtp()));

        } catch (Exception e) {
            logger.error("Error fetching commodity live prices: {}", e.getMessage());
        }
    }

    // Process option chains and calculate closest index & step dynamically
    private void processOptionChains() {
        // Index option chains
        Map<String, Oc> indexChains = Map.of(
                "NF", derivativeIndexApiUtility.getNifty50().getOptionChain(),
                "BN", derivativeIndexApiUtility.getBankNifty().getOptionChain(),
                "FN", derivativeIndexApiUtility.getFinNifty().getOptionChain(),
                "MC", derivativeIndexApiUtility.getMidCap().getOptionChain(),
                "BSE", derivativeIndexApiUtility.getBSE().getOptionChain(),
                "MCX", derivativeIndexApiUtility.getMCX().getOptionChain()
        );

        // Equity option chains
        Map<String, Oc> equityChains = Map.of(
                "HB", derivativeEquityApiUtility.getHDFC().getOptionChain(),
                "IB", derivativeEquityApiUtility.getICICI().getOptionChain(),
                "RI", derivativeEquityApiUtility.getReliance().getOptionChain(),
                "INF", derivativeEquityApiUtility.getInfosys().getOptionChain(),
                "ATL", derivativeEquityApiUtility.getAirtel().getOptionChain(),
                "TCS", derivativeEquityApiUtility.getTCS().getOptionChain(),
                "BJ", derivativeEquityApiUtility.getBajaj().getOptionChain(),
                "SBI", derivativeEquityApiUtility.getSBI().getOptionChain()
        );

        // Process all indexes`
        for (String code : indexNames.keySet()) {
            List<Ocs> chain = indexChains.get(code).getOptionChains();
            int livePrice = livePrices.get(code);
            int idx = findClosestStrikeIndex(chain, livePrice * 100);
            optionIndexes.put(code, idx);

            // Dynamic step calculation
            int step = chain.size() > 1 ? chain.get(idx + 1).getStrikePrice() - chain.get(idx).getStrikePrice() : 0;
            step = step/100;
            optionSteps.put(code, step);
            optionSize.put(code, chain.size());
            optionExpiry.put(code, indexChains.get(code).getExpiryDetailsDto().currentExpiry);
            logger.info("Index: {} | LivePrice: {} | ClosestIndex: {} | Step: {}", code, livePrice, idx, step);
        }

        // Process all equities
        for (String code : equityNames.keySet()) {
            List<Ocs> chain = equityChains.get(code).getOptionChains();
            int livePrice = livePrices.get(code);
            int idx = findClosestStrikeIndex(chain, livePrice * 100);
            optionIndexes.put(code, idx);

            int step = chain.size() > 1 ? chain.get(idx + 1).getStrikePrice() - chain.get(idx).getStrikePrice() : 0;
            step = step/100;
            optionSteps.put(code, step);
            optionSize.put(code, chain.size());
            optionExpiry.put(code, equityChains.get(code).getExpiryDetailsDto().currentExpiry);
            logger.info("Equity: {} | LivePrice: {} | ClosestIndex: {} | Step: {}", code, livePrice, idx, step);
        }
    }

    /**
     * Process commodity option chains
     */
    private void processCommodityOptionChains() {
        Map<String, Oc> commodityChains = new HashMap<>();
        commodityDerivativeApi.getGold().ifPresent(gold -> commodityChains.put("GD", gold.getOptionChain()));
        commodityDerivativeApi.getGoldMini().ifPresent(goldMini -> commodityChains.put("GDM", goldMini.getOptionChain()));
        commodityDerivativeApi.getCrudeOil().ifPresent(crudeOil -> commodityChains.put("CL", crudeOil.getOptionChain()));
        commodityDerivativeApi.getCrudeOilMini().ifPresent(crudeOilMini -> commodityChains.put("CLM", crudeOilMini.getOptionChain()));
        commodityDerivativeApi.getNatGas().ifPresent(natGas -> commodityChains.put("NG", natGas.getOptionChain()));
        commodityDerivativeApi.getNatGasMini().ifPresent(natGasMini -> commodityChains.put("NGM", natGasMini.getOptionChain()));

        // Process all commodities
        for (String code : commodityNames.keySet()) {
            if (!commodityChains.containsKey(code)) continue;

            List<Ocs> chain = commodityChains.get(code).getOptionChains();
            int livePrice = livePrices.getOrDefault(code, 0);
            int idx = findClosestStrikeIndex(chain, livePrice * 100);
            optionIndexes.put(code, idx);

            int step = chain.size() > 1 ? chain.get(idx + 1).getStrikePrice() - chain.get(idx).getStrikePrice() : 0;
            step = step/100;
            optionSteps.put(code, step);
            optionSize.put(code, chain.size());
            optionExpiry.put(code, commodityChains.get(code).getExpiryDetailsDto().currentExpiry);

            logger.info("Commodity: {} | LivePrice: {} | ClosestIndex: {} | Step: {}", code, livePrice, idx, step);
        }
    }

    // Binary search for closest strike
    private int findClosestStrikeIndex(List<Ocs> list, double livePrice) {
        int low = 0, high = list.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int midVal = list.get(mid).getStrikePrice();
            if (midVal == livePrice) return mid;
            else if (midVal < livePrice) low = mid + 1;
            else high = mid - 1;
        }
        if (low >= list.size()) return high;
        else if (high < 0) return low;
        return Math.abs(list.get(low).getStrikePrice() - livePrice) < Math.abs(list.get(high).getStrikePrice() - livePrice) ? low : high;
    }

    // Init Nst fields after fetching live prices and option chains
    private void initNst() {
        // Indexes
        Nst.nifty50CurrentExpiryDate = optionExpiry.get("NF");
        Nst.bankNiftyCurrentExpiryDate = optionExpiry.get("BN");
        Nst.finNiftyCurrentExpiryDate = optionExpiry.get("FN");
        Nst.midCapCurrentExpiryDate = optionExpiry.get("MC");
        Nst.bseCurrentExpiryDate = optionExpiry.get("BSE");
        Nst.mcxExpiryDate = optionExpiry.get("MCX");

        // Equities
        Nst.equityExpiryDate = optionExpiry.get("HB"); // primary equity example

        // Live prices
        Nst.nfLivePrice = livePrices.get("NF");
        Nst.bnLivePrice = livePrices.get("BN");
        Nst.finLivePrice = livePrices.get("FN");
        Nst.midLivePrice = livePrices.get("MC");
        Nst.bseLivePrice = livePrices.get("BSE");
        Nst.mcxLivePrice = livePrices.get("MCX");

        Nst.hdfcLivePrice = livePrices.get("HB");
        Nst.iciciLivePrice = livePrices.get("IB");
        Nst.relianceLivePrice = livePrices.get("RI");
        Nst.airtelLivePrice = livePrices.get("ATL");
        Nst.infosysLivePrice = livePrices.get("INF");
        Nst.tcsLivePrice = livePrices.get("TCS");
        Nst.bajajLivePrice = livePrices.get("BJ");
        Nst.sbiLivePrice = livePrices.get("SBI");

        // Closest option indexes
        Nst.nfIdx = optionIndexes.get("NF");
        Nst.bnIdx = optionIndexes.get("BN");
        Nst.finIdx = optionIndexes.get("FN");
        Nst.midIdx = optionIndexes.get("MC");
        Nst.bseIdx = optionIndexes.get("BSE");
        Nst.mcxIdx = optionIndexes.get("MCX");

        Nst.hdfcIdx = optionIndexes.get("HB");
        Nst.iciciIdx = optionIndexes.get("IB");
        Nst.relianceIdx = optionIndexes.get("RI");
        Nst.airtelIdx = optionIndexes.get("ATL");
        Nst.infosysIdx = optionIndexes.get("INF");
        Nst.tcsIdx = optionIndexes.get("TCS");
        Nst.bajajIdx = optionIndexes.get("BJ");
        Nst.sbiIdx = optionIndexes.get("SBI");

        // Option steps
        Nst.nfStrike = optionSteps.get("NF");
        Nst.bnStrike = optionSteps.get("BN");
        Nst.finStrike = optionSteps.get("FN");
        Nst.midStrike = optionSteps.get("MC");
        Nst.bseStrike = optionSteps.get("BSE");
        Nst.mcxStrike = optionSteps.get("MCX");

        Nst.hdfcStrike = optionSteps.get("HB");
        Nst.iciciStrike = optionSteps.get("IB");
        Nst.relianceStrike = optionSteps.get("RI");
        Nst.airtelStrike = optionSteps.get("ATL");
        Nst.infosysStrike = optionSteps.get("INF");
        Nst.tcsStrike = optionSteps.get("TCS");
        Nst.bajajStrike = optionSteps.get("BJ");
        Nst.sbiStrike = optionSteps.get("SBI");

        // Option chain sizes
        Nst.nfL = optionSize.get("NF");
        Nst.bnL = optionSize.get("BN");
        Nst.finL = optionSize.get("FN");
        Nst.midL = optionSize.get("MC");
        Nst.bseL = optionSize.get("BSE");
        Nst.mcxL = optionSize.get("MCX");

        Nst.hdfcL = optionSize.get("HB");
        Nst.iciciL = optionSize.get("IB");
        Nst.relianceL = optionSize.get("RI");
        Nst.airtelL = optionSize.get("ATL");
        Nst.infosysL = optionSize.get("INF");
        Nst.tcsL = optionSize.get("TCS");
        Nst.bajajL = optionSize.get("BJ");
        Nst.sbiL = optionSize.get("SBI");

        logger.info("Nst fields initialized successfully.");
    }

    /**
     * Initialize Nst commodity fields
     */
    private void initNstCommodityFields() {
        // Commodity Expiry Dates (separate for each)
        Nst.goldExpiryDate = optionExpiry.getOrDefault("GD", "");
        Nst.goldMiniExpiryDate = optionExpiry.getOrDefault("GDM", "");
        Nst.crudeOilExpiryDate = optionExpiry.getOrDefault("CL", "");
        Nst.crudeOilMiniExpiryDate = optionExpiry.getOrDefault("CLM", "");
        Nst.natGasExpiryDate = optionExpiry.getOrDefault("NG", "");
        Nst.natGasMiniExpiryDate = optionExpiry.getOrDefault("NGM", "");

        // Live Prices
        Nst.goldLivePrice = livePrices.getOrDefault("GD", 0);
        Nst.goldMiniLivePrice = livePrices.getOrDefault("GDM", 0);
        Nst.crudeOilLivePrice = livePrices.getOrDefault("CL", 0);
        Nst.crudeOilMiniLivePrice = livePrices.getOrDefault("CLM", 0);
        Nst.natGasLivePrice = livePrices.getOrDefault("NG", 0);
        Nst.natGasMiniLivePrice = livePrices.getOrDefault("NGM", 0);

        // Indexes
        Nst.goldIdx = optionIndexes.getOrDefault("GD", 0);
        Nst.goldMiniIdx = optionIndexes.getOrDefault("GDM", 0);
        Nst.crudeOilIdx = optionIndexes.getOrDefault("CL", 0);
        Nst.crudeOilMiniIdx = optionIndexes.getOrDefault("CLM", 0);
        Nst.natGasIdx = optionIndexes.getOrDefault("NG", 0);
        Nst.natGasMiniIdx = optionIndexes.getOrDefault("NGM", 0);

        // Strikes
        Nst.goldStrike = optionSteps.getOrDefault("GD", 0);
        Nst.goldMiniStrike = optionSteps.getOrDefault("GDM", 0);
        Nst.crudeOilStrike = optionSteps.getOrDefault("CL", 0);
        Nst.crudeOilMiniStrike = optionSteps.getOrDefault("CLM", 0);
        Nst.natGasStrike = optionSteps.getOrDefault("NG", 0);
        Nst.natGasMiniStrike = optionSteps.getOrDefault("NGM", 0);

        // Sizes
        Nst.goldL = optionSize.getOrDefault("GD", 0);
        Nst.goldMiniL = optionSize.getOrDefault("GDM", 0);
        Nst.crudeOilL = optionSize.getOrDefault("CL", 0);
        Nst.crudeOilMiniL = optionSize.getOrDefault("CLM", 0);
        Nst.natGasL = optionSize.getOrDefault("NG", 0);
        Nst.natGasMiniL = optionSize.getOrDefault("NGM", 0);

        logger.info("Nst commodity fields initialized successfully.");
    }

    // Optional: Check if the app can execute logic based on time
    public boolean canExecute() {
        LocalTime now = LocalTime.now();
        DayOfWeek day = LocalDate.now().getDayOfWeek();
        boolean timeAllowed = !now.isBefore(LocalTime.of(5, 0)) && now.isBefore(LocalTime.of(10, 0));
        boolean dayAllowed = day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
        return timeAllowed && dayAllowed;
    }

    private void initFilterMaster() {
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("ddMMMyyyy", Locale.ENGLISH);

        filterMaster.put("NIFTY", formatDate(Nst.nifty50CurrentExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("BANKNIFTY", formatDate(Nst.bankNiftyCurrentExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("FINNIFTY", formatDate(Nst.finNiftyCurrentExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("MIDCPNIFTY", formatDate(Nst.midCapCurrentExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("SENSEX", formatDate(Nst.bseCurrentExpiryDate, inputFormatter, outputFormatter));

        // Commodities
        filterMaster.put("MCX", formatDate(Nst.mcxExpiryDate, inputFormatter, outputFormatter));
        /*filterMaster.put("CRUDEOIL", formatDate(Nst.crudeOilExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("CRUDEOILM", formatDate(Nst.crudeOilMiniExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("NATURALGAS", formatDate(Nst.natGasExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("NATGASMINI", formatDate(Nst.natGasMiniExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("GOLD", formatDate(Nst.goldExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("GOLDM", formatDate(Nst.goldMiniExpiryDate, inputFormatter, outputFormatter));*/

        // Equities
        /*filterMaster.put("HDFCBANK", formatDate(Nst.equityExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("ICICIBANK", formatDate(Nst.equityExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("RELIANCE", formatDate(Nst.equityExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("INFY", formatDate(Nst.equityExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("BHARTIARTL", formatDate(Nst.equityExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("TCS", formatDate(Nst.equityExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("BAJAJFINSV", formatDate(Nst.equityExpiryDate, inputFormatter, outputFormatter));
        filterMaster.put("SBIN", formatDate(Nst.equityExpiryDate, inputFormatter, outputFormatter));*/

        System.out.println("✅ Filter Master initialized: " + filterMaster.size() + " entries");
    }

    private String formatDate(String inputDate, DateTimeFormatter inputFormatter, DateTimeFormatter outputFormatter) {
        try {
            if (inputDate == null || inputDate.isBlank()) return "";
            LocalDate date = LocalDate.parse(inputDate, inputFormatter);
            return date.format(outputFormatter).toUpperCase(Locale.ENGLISH);
        } catch (Exception e) {
            System.err.println("⚠️ Date format error for: " + inputDate);
            return inputDate; // fallback
        }
    }
}
