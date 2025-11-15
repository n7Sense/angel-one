package nst.siddhi.angelone.service;


import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.domain.sql.MasterContract;
import nst.siddhi.angelone.dto.StrikeOptionDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
@Slf4j
public class NiftyOptionsService {

    @Autowired private BalanceService balanceService;

    private final MasterDataService masterDataService;
    private final MarketDataService marketDataService;
    private final OrderService orderService;

    public NiftyOptionsService(MasterDataService masterDataService,
                               MarketDataService marketDataService,
                               OrderService orderService) {
        this.masterDataService = masterDataService;
        this.marketDataService = marketDataService;
        this.orderService = orderService;
    }

    /**
     * Get strike options with LTP for given strikes
     */
    public HashMap<String, List<StrikeOptionDTO>> getStrikeOptions(HashMap<String, ArrayList<Integer>> niftyStrikes) {

        HashMap<String, List<StrikeOptionDTO>> result = new HashMap<>();

        // Get nearest expiry
        String expiry = masterDataService.getNearestExpiry("NIFTY");
        if (expiry == null) {
            log.error("No expiry found for NIFTY");
            return result;
        }

        log.info("Using expiry date: {}", expiry);

        // Process Call strikes
        List<StrikeOptionDTO> callOptions = new ArrayList<>();
        if (niftyStrikes.containsKey("call")) {
            for (Integer strike : niftyStrikes.get("call")) {
                StrikeOptionDTO option = getStrikeOption("NIFTY", strike, "CALL", expiry);
                if (option != null) {
                    callOptions.add(option);
                }
            }
        }
        result.put("call", callOptions);

        // Process Put strikes
        List<StrikeOptionDTO> putOptions = new ArrayList<>();
        if (niftyStrikes.containsKey("put")) {
            for (Integer strike : niftyStrikes.get("put")) {
                StrikeOptionDTO option = getStrikeOption("NIFTY", strike, "PUT", expiry);
                if (option != null) {
                    putOptions.add(option);
                }
            }
        }
        result.put("put", putOptions);

        return result;
    }

    /**
     * Get single strike option with LTP
     */
    private StrikeOptionDTO getStrikeOption(String symbol, Integer strike,
                                            String optionType, String expiry) {
        try {
            // Find contract
            MasterContract contract = masterDataService.findNiftyOption(
                    symbol, strike, optionType, expiry);

            if (contract == null) {
                log.warn("Contract not found for {} {} {}", symbol, strike, optionType);
                return null;
            }

            // Get LTP
            BigDecimal ltp = marketDataService.getLTP(
                    contract.getExchange(),
                    contract.getToken(),
                    contract.getTradingSymbol());

            StrikeOptionDTO dto = new StrikeOptionDTO();
            dto.setStrike(strike);
            dto.setTradingSymbol(contract.getTradingSymbol());
            dto.setSymbolToken(contract.getToken());
            dto.setLtp(ltp);
            dto.setOptionType(contract.getOptionType());
            dto.setLotSize(contract.getLotSize().intValue());

            return dto;

        } catch (Exception e) {
            log.error("Error getting strike option for {} {} {}",
                    symbol, strike, optionType, e);
            return null;
        }
    }

    /**
     * Execute trade
     */
    public String executeTrade(Integer strike, String optionType,
                               String transactionType, String orderType,
                               BigDecimal limitPrice, Integer quantity, BigDecimal ltp) {
        try {
            // Get nearest expiry
                String expiry = masterDataService.getNearestExpiry("NIFTY");
            if (expiry == null) {
                throw new RuntimeException("No expiry found for NIFTY");
            }

            // Find contract
            MasterContract contract = masterDataService.findNiftyOption(
                    "NIFTY", strike, optionType, expiry);

            if (contract == null) {
                throw new RuntimeException("Contract not found for strike: " + strike);
            }

            log.info("Executing {} {} order for {} at strike {}",
                    transactionType, orderType, contract.getTradingSymbol(), strike);

            // In placeOrder() method, before placing order:
            /*if(limitPrice == null) {
                BigDecimal requiredMargin = ltp.multiply(
                        contract.getLotSize().multiply(new BigDecimal(quantity))
                );

                if (!balanceService.hasSufficientBalance(requiredMargin)) {
                    throw new RuntimeException(
                            "Order rejected due to insufficient balance. Required: ₹" + requiredMargin
                    );
                }
            } else {
                BigDecimal requiredMargin = limitPrice.multiply(
                        contract.getLotSize().multiply(new BigDecimal(quantity))
                );

                if (!balanceService.hasSufficientBalance(requiredMargin)) {
                    throw new RuntimeException(
                            "Order rejected due to insufficient balance. Required: ₹" + requiredMargin
                    );
                }
            }*/


            // Place order
            String orderId = orderService.placeOrder(contract, transactionType, orderType, limitPrice, quantity);

            return orderId;

        } catch (Exception e) {
            log.error("Failed to execute trade", e);
            throw new RuntimeException("Trade execution failed: " + e.getMessage());
        }
    }

    /**
     * Exit position (Square off)
     */
    public String exitPosition(String tradingSymbol, String orderType,
                               BigDecimal limitPrice, Integer quantity) {
        try {
            // Get contract
            MasterContract contract = masterDataService.getContractByTradingSymbol(tradingSymbol);
            if (contract == null) {
                throw new RuntimeException("Contract not found: " + tradingSymbol);
            }

            // Determine transaction type (opposite of current position)
            // For simplicity, assuming we're exiting a BUY position, so we SELL
            String transactionType = "SELL";

            log.info("Exiting position for {} with {} order", tradingSymbol, orderType);

            // Place exit order
            String orderId = orderService.placeOrder(
                    contract, transactionType, orderType, limitPrice, quantity);

            return orderId;

        } catch (Exception e) {
            log.error("Failed to exit position", e);
            throw new RuntimeException("Exit failed: " + e.getMessage());
        }
    }
}
