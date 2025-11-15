package nst.siddhi.angelone.service;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.config.AngelOneProperties;
import nst.siddhi.angelone.domain.sql.TradeOrder;
import nst.siddhi.angelone.domain.sql.TradePosition;
import nst.siddhi.angelone.repository.TradeOrderRepository;
import nst.siddhi.angelone.repository.TradePositionRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class BrokerSyncService {

    private final WebClient webClient;
    private final AngelOneProperties properties;
    private final TokenManagerService tokenManager;
    private final TradeOrderRepository orderRepository;
    private final TradePositionRepository positionRepository;

    public BrokerSyncService(WebClient webClient,
                             AngelOneProperties properties,
                             TokenManagerService tokenManager,
                             TradeOrderRepository orderRepository,
                             TradePositionRepository positionRepository) {
        this.webClient = webClient;
        this.properties = properties;
        this.tokenManager = tokenManager;
        this.orderRepository = orderRepository;
        this.positionRepository = positionRepository;
    }

    /**
     * Sync orders from Angel One broker
     * Scheduled to run every 5 seconds during market hours
     */
    //@Scheduled(fixedRate = 5000) // 5 seconds
    @Transactional
    public void syncOrdersFromBroker() {
        try {
            log.debug("Starting order sync from broker...");

            String token = tokenManager.getValidToken();

            // Get all orders from Angel One
            String response = webClient.get()
                    .uri(properties.getApi().getOrderbook())
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("X-UserType", "USER")
                    .header("X-SourceID", "WEB")
                    .header("X-ClientLocalIP", "192.168.1.1")
                    .header("X-ClientPublicIP", "106.193.147.98")
                    .header("X-MACAddress", "fe80::216e:6507:4b90:3719")
                    .header("X-PrivateKey", properties.getApi().getKey())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response == null) {
                log.warn("Empty response from order book API");
                return;
            }

            JSONObject jsonResponse = new JSONObject(response);

            if (!"true".equalsIgnoreCase(jsonResponse.optString("status"))) {
                log.warn("Order book API returned error: {}",
                        jsonResponse.optString("message"));
                return;
            }

            JSONArray orders = jsonResponse.optJSONArray("data");
            if (orders == null || orders.length() == 0) {
                log.debug("No orders found in broker");
                return;
            }

            int inserted = 0;
            int updated = 0;
            int executedCount = 0;

            // Process each order
            for (int i = 0; i < orders.length(); i++) {
                JSONObject brokerOrder = orders.getJSONObject(i);

                String orderId = brokerOrder.optString("orderid");
                String status = mapBrokerStatus(brokerOrder.optString("orderstatus"));

                // Check if order exists in DB
                Optional<TradeOrder> existingOrder = orderRepository.findByOrderId(orderId);

                if (existingOrder.isEmpty()) {
                    // Insert new order
                    TradeOrder newOrder = createOrderFromBrokerData(brokerOrder);
                    orderRepository.save(newOrder);
                    inserted++;

                    // If executed, create position
                    if ("COMPLETE".equalsIgnoreCase(status)) {
                        createOrUpdatePosition(newOrder, brokerOrder);
                        executedCount++;
                    }

                } else {
                    // Update existing order
                    TradeOrder order = existingOrder.get();
                    String oldStatus = order.getStatus();

                    if (!status.equals(oldStatus)) {
                        updateOrderFromBrokerData(order, brokerOrder);
                        orderRepository.save(order);
                        updated++;

                        // If newly executed, create/update position
                        if ("COMPLETE".equalsIgnoreCase(status) &&
                                !"COMPLETE".equalsIgnoreCase(oldStatus)) {
                            createOrUpdatePosition(order, brokerOrder);
                            executedCount++;
                        }
                    }
                }
            }

            if (inserted > 0 || updated > 0 || executedCount > 0) {
                log.info("Order Sync: Inserted={}, Updated={}, Executed={}",
                        inserted, updated, executedCount);
            }

        } catch (Exception e) {
            log.error("Error syncing orders from broker", e);
        }
    }

    /**
     * Create TradeOrder from broker data
     */
    private TradeOrder createOrderFromBrokerData(JSONObject brokerOrder) {
        TradeOrder order = new TradeOrder();

        order.setOrderId(brokerOrder.optString("orderid"));
        order.setTradingSymbol(brokerOrder.optString("tradingsymbol"));
        order.setSymbolToken(brokerOrder.optString("symboltoken"));
        order.setExchange(brokerOrder.optString("exchange"));
        order.setTransactionType(brokerOrder.optString("transactiontype"));
        order.setOrderType(brokerOrder.optString("ordertype"));
        order.setProductType(brokerOrder.optString("producttype"));
        order.setQuantity(brokerOrder.optInt("quantity", 0));
        order.setPrice(brokerOrder.optBigDecimal("price", BigDecimal.ZERO));
        order.setTriggerPrice(brokerOrder.optBigDecimal("triggerprice", BigDecimal.ZERO));
        order.setDuration(brokerOrder.optString("duration", "DAY"));
        order.setStatus(mapBrokerStatus(brokerOrder.optString("orderstatus")));
        order.setAveragePrice(brokerOrder.optBigDecimal("averageprice", BigDecimal.ZERO));
        order.setFilledQuantity(brokerOrder.optInt("filledshares", 0));
        order.setRejectReason(brokerOrder.optString("text", ""));

        // Parse order time
        String orderTime = brokerOrder.optString("ordertime");
        order.setOrderTime(parseDateTime(orderTime));

        // Parse update time
        String updateTime = brokerOrder.optString("updatetime");
        order.setUpdateTime(parseDateTime(updateTime));

        order.setRemarks("Synced from broker");

        return order;
    }

    /**
     * Update existing order from broker data
     */
    private void updateOrderFromBrokerData(TradeOrder order, JSONObject brokerOrder) {
        order.setStatus(mapBrokerStatus(brokerOrder.optString("orderstatus")));
        order.setAveragePrice(brokerOrder.optBigDecimal("averageprice", BigDecimal.ZERO));
        order.setFilledQuantity(brokerOrder.optInt("filledshares", 0));
        order.setTriggerPrice(brokerOrder.optBigDecimal("triggerprice", BigDecimal.ZERO));
        order.setRejectReason(brokerOrder.optString("text", ""));

        String updateTime = brokerOrder.optString("updatetime");
        order.setUpdateTime(parseDateTime(updateTime));
    }

    /**
     * Create or update position when order is executed
     */
    @Transactional
    protected void createOrUpdatePosition(TradeOrder order, JSONObject brokerOrder) {
        try {
            String tradingSymbol = order.getTradingSymbol();
            int filledQty = brokerOrder.optInt("filledshares", 0);
            BigDecimal avgPrice = brokerOrder.optBigDecimal("averageprice", BigDecimal.ZERO);

            if (filledQty == 0 || avgPrice.compareTo(BigDecimal.ZERO) == 0) {
                return; // Not executed or invalid data
            }

            Optional<TradePosition> existingPosition =
                    positionRepository.findByTradingSymbol(tradingSymbol);

            TradePosition position;

            if (existingPosition.isEmpty()) {
                // Create new position
                position = new TradePosition();
                position.setTradingSymbol(tradingSymbol);
                position.setSymbolToken(order.getSymbolToken());
                position.setExchange(order.getExchange());
                position.setProductType(order.getProductType());
                position.setEntryTime(LocalDateTime.now());
                position.setStatus("OPEN");

                if ("BUY".equalsIgnoreCase(order.getTransactionType())) {
                    position.setNetQuantity(filledQty);
                    position.setAveragePrice(avgPrice);
                } else { // SELL
                    position.setNetQuantity(-filledQty);
                    position.setAveragePrice(avgPrice);
                }

            } else {
                // Update existing position
                position = existingPosition.get();

                if ("BUY".equalsIgnoreCase(order.getTransactionType())) {
                    int newQty = position.getNetQuantity() + filledQty;
                    BigDecimal newAvg = calculateNewAverage(
                            position.getAveragePrice(), position.getNetQuantity(),
                            avgPrice, filledQty
                    );
                    position.setNetQuantity(newQty);
                    position.setAveragePrice(newAvg);

                } else { // SELL
                    int newQty = position.getNetQuantity() - filledQty;
                    position.setNetQuantity(newQty);

                    // Close position if quantity becomes zero
                    if (newQty == 0) {
                        position.setStatus("CLOSED");
                        position.setExitTime(LocalDateTime.now());
                    }
                }
            }

            position.setLastUpdated(LocalDateTime.now());
            positionRepository.save(position);

            log.info("Position updated: {} - Qty: {}", tradingSymbol, position.getNetQuantity());

        } catch (Exception e) {
            log.error("Error creating/updating position", e);
        }
    }

    /**
     * Calculate new average price
     */
    private BigDecimal calculateNewAverage(BigDecimal oldAvg, int oldQty,
                                           BigDecimal newPrice, int newQty) {
        if (oldQty == 0) return newPrice;

        BigDecimal totalCost = oldAvg.multiply(new BigDecimal(Math.abs(oldQty)))
                .add(newPrice.multiply(new BigDecimal(newQty)));
        return totalCost.divide(new BigDecimal(Math.abs(oldQty) + newQty),
                2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Map broker status to our standard status
     */
    private String mapBrokerStatus(String brokerStatus) {
        if (brokerStatus == null) return "PENDING";

        Map<String, String> statusMap = new HashMap<>();
        statusMap.put("complete", "COMPLETE");
        statusMap.put("executed", "COMPLETE");
        statusMap.put("open", "OPEN");
        statusMap.put("pending", "PENDING");
        statusMap.put("rejected", "REJECTED");
        statusMap.put("cancelled", "CANCELLED");
        statusMap.put("trigger pending", "PENDING");
        statusMap.put("after market order req received", "PENDING");

        return statusMap.getOrDefault(brokerStatus.toLowerCase(), brokerStatus.toUpperCase());
    }

    /**
     * Parse datetime string from broker
     */
    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) {
            return LocalDateTime.now();
        }

        try {
            // Format: "03-Nov-2024 14:30:25" or similar
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");
            return LocalDateTime.parse(dateTimeStr, formatter);
        } catch (Exception e) {
            log.debug("Could not parse datetime: {}", dateTimeStr);
            return LocalDateTime.now();
        }
    }
}
