package nst.siddhi.angelone.service;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.config.AngelOneProperties;
import nst.siddhi.angelone.domain.sql.MasterContract;
import nst.siddhi.angelone.domain.sql.TradeOrder;
import nst.siddhi.angelone.domain.sql.TradePosition;
import nst.siddhi.angelone.dto.OrderRequest;
import nst.siddhi.angelone.dto.OrderResponse;
import nst.siddhi.angelone.repository.TradeOrderRepository;
import nst.siddhi.angelone.repository.TradePositionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.scheduling.annotation.Async;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class OrderService {

    private final WebClient webClient;
    private final AngelOneProperties properties;
    private final TokenManagerService tokenManager;
    private final TradeOrderRepository tradeOrderRepository;
    private final TradePositionRepository tradePositionRepository;

    public OrderService(WebClient webClient,
                        AngelOneProperties properties,
                        TokenManagerService tokenManager,
                        TradeOrderRepository tradeOrderRepository,
                        TradePositionRepository tradePositionRepository) {
        this.webClient = webClient;
        this.properties = properties;
        this.tokenManager = tokenManager;
        this.tradeOrderRepository = tradeOrderRepository;
        this.tradePositionRepository = tradePositionRepository;
    }

    /**
     * Place an order
     */
    @Transactional
    public String placeOrder(MasterContract contract,
                             String transactionType,
                             String orderType,
                             BigDecimal limitPrice,
                             Integer quantity) {
        try {
            String token = tokenManager.getValidToken();

            // Calculate total quantity (lots * lot size)
            int totalQuantity = quantity * contract.getLotSize().intValue();

            OrderRequest request = new OrderRequest();
            request.setTradingsymbol(contract.getTradingSymbol());
            request.setSymboltoken(contract.getToken());
            request.setTransactiontype(transactionType);
            request.setExchange(contract.getExchange());
            request.setOrdertype(orderType);
            request.setProducttype("INTRADAY"); // Changed from MIS to INTRADAY
            request.setDuration("DAY");
            request.setQuantity(String.valueOf(totalQuantity));

            // Set price for limit orders
            if ("LIMIT".equalsIgnoreCase(orderType) && limitPrice != null) {
                request.setPrice(limitPrice.toString());
            } else {
                request.setPrice("0");
            }

            request.setSquareoff("0");
            request.setStoploss("0");

            log.info("Placing {} {} order for {} - Qty: {} (lots: {})",
                    transactionType, orderType, contract.getTradingSymbol(),
                    totalQuantity, quantity);

            OrderResponse response = webClient.post()
                    .uri(properties.getApi().getOrder())
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("X-UserType", "USER")
                    .header("X-SourceID", "WEB")
                    .header("X-ClientLocalIP", "192.168.1.1")
                    .header("X-ClientPublicIP", "106.193.147.98")
                    .header("X-MACAddress", "fe80::216e:6507:4b90:3719")
                    .header("X-PrivateKey", properties.getApi().getKey())
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(OrderResponse.class)
                    .block();

            if (response != null && "true".equalsIgnoreCase(response.getStatus())) {
                String orderId = response.getData().getOrderid();

                // Save order to database
                TradeOrder tradeOrder = new TradeOrder();
                tradeOrder.setOrderId(orderId);
                tradeOrder.setTradingSymbol(contract.getTradingSymbol());
                tradeOrder.setSymbolToken(contract.getToken());
                tradeOrder.setExchange(contract.getExchange());
                tradeOrder.setTransactionType(transactionType);
                tradeOrder.setOrderType(orderType);
                tradeOrder.setProductType("INTRADAY");
                tradeOrder.setQuantity(totalQuantity);
                tradeOrder.setPrice(limitPrice);
                tradeOrder.setDuration("DAY");
                tradeOrder.setStatus("PENDING");
                tradeOrder.setOrderTime(LocalDateTime.now());
                tradeOrder.setRemarks("Placed via Siddhi");

                tradeOrderRepository.save(tradeOrder);

                log.info("✅ Order placed successfully. Order ID: {}", orderId);

                // Start async order status tracking
                trackOrderStatusAsync(orderId, contract);

                return orderId;

            } else {
                String errorMsg = response != null ? response.getMessage() : "Unknown error";
                log.error("Order placement failed: {}", errorMsg);
                throw new RuntimeException("Order placement failed: " + errorMsg);
            }

        } catch (Exception e) {
            log.error("Exception while placing order", e);
            throw new RuntimeException("Failed to place order: " + e.getMessage());
        }
    }

    /**
     * Track order status asynchronously and update position when complete
     */
    @Async
    public CompletableFuture<Void> trackOrderStatusAsync(String orderId, MasterContract contract) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Wait a few seconds for order to execute
                Thread.sleep(3000);

                // Check order status up to 5 times (every 2 seconds)
                for (int i = 0; i < 5; i++) {
                    try {
                        OrderStatusResult result = checkOrderStatus(orderId);

                        if (result != null) {
                            updateOrderAndPosition(orderId, result, contract);

                            // If complete, stop checking
                            if ("COMPLETE".equalsIgnoreCase(result.status) ||
                                    "REJECTED".equalsIgnoreCase(result.status) ||
                                    "CANCELLED".equalsIgnoreCase(result.status)) {
                                break;
                            }
                        }

                        Thread.sleep(2000); // Wait 2 seconds before next check

                    } catch (Exception e) {
                        log.warn("Error checking order status (attempt {}): {}", i + 1, e.getMessage());
                    }
                }

            } catch (Exception e) {
                log.error("Error in order status tracking for {}", orderId, e);
            }
        });
    }

    /**
     * Check order status from Angel One API
     */
    private OrderStatusResult checkOrderStatus(String orderId) {
        try {
            String token = tokenManager.getValidToken();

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

            if (response == null) return null;

            JSONObject jsonResponse = new JSONObject(response);

            if (!"true".equalsIgnoreCase(jsonResponse.optString("status"))) {
                return null;
            }

            JSONArray orders = jsonResponse.optJSONArray("data");
            if (orders == null) return null;

            // Find our order
            for (int i = 0; i < orders.length(); i++) {
                JSONObject order = orders.getJSONObject(i);
                String currentOrderId = order.optString("orderid");

                if (orderId.equals(currentOrderId)) {
                    OrderStatusResult result = new OrderStatusResult();
                    result.status = order.optString("orderstatus", "PENDING");
                    result.averagePrice = order.optBigDecimal("averageprice", BigDecimal.ZERO);
                    result.filledQuantity = order.optInt("filledshares", 0);
                    result.triggerPrice = order.optBigDecimal("triggerprice", BigDecimal.ZERO);
                    result.transactionType = order.optString("transactiontype", "");

                    log.info("Order {} status: {} (filled: {})", orderId, result.status, result.filledQuantity);
                    return result;
                }
            }

        } catch (Exception e) {
            log.error("Error fetching order status for {}", orderId, e);
        }

        return null;
    }

    /**
     * Update order and create/update position
     */
    @Transactional
    public void updateOrderAndPosition(String orderId, OrderStatusResult result, MasterContract contract) {
        try {
            // Update order
            tradeOrderRepository.findByOrderId(orderId).ifPresent(order -> {
                order.setStatus(result.status);
                order.setAveragePrice(result.averagePrice);
                order.setFilledQuantity(result.filledQuantity);
                order.setTriggerPrice(result.triggerPrice);
                order.setUpdateTime(LocalDateTime.now());
                tradeOrderRepository.save(order);

                log.info("Updated order {} with status: {}", orderId, result.status);
            });

            // If order is complete, update/create position
            if ("COMPLETE".equalsIgnoreCase(result.status) && result.filledQuantity > 0) {
                updatePosition(contract, result);
            }

        } catch (Exception e) {
            log.error("Error updating order and position for {}", orderId, e);
        }
    }

    /**
     * Update or create position
     */
    @Transactional
    protected void updatePosition(MasterContract contract, OrderStatusResult result) {
        try {
            String tradingSymbol = contract.getTradingSymbol();

            TradePosition position = tradePositionRepository
                    .findByTradingSymbol(tradingSymbol)
                    .orElse(new TradePosition());

            boolean isNew = position.getId() == null;

            if (isNew) {
                // New position
                position.setTradingSymbol(tradingSymbol);
                position.setSymbolToken(contract.getToken());
                position.setExchange(contract.getExchange());
                position.setProductType("INTRADAY");
                position.setEntryTime(LocalDateTime.now());
                position.setStatus("OPEN");
            }

            // Update quantity and average price
            if ("BUY".equalsIgnoreCase(result.transactionType)) {
                int newQty = position.getNetQuantity() + result.filledQuantity;
                BigDecimal newAvgPrice = calculateNewAverage(
                        position.getAveragePrice(), position.getNetQuantity(),
                        result.averagePrice, result.filledQuantity
                );
                position.setNetQuantity(newQty);
                position.setAveragePrice(newAvgPrice);
            } else { // SELL
                int newQty = position.getNetQuantity() - result.filledQuantity;
                position.setNetQuantity(newQty);

                // If position closed
                if (newQty == 0) {
                    position.setStatus("CLOSED");
                    position.setExitTime(LocalDateTime.now());
                }
            }

            position.setLastUpdated(LocalDateTime.now());
            tradePositionRepository.save(position);

            log.info("✅ Position updated: {} - Qty: {} - Avg Price: {}",
                    tradingSymbol, position.getNetQuantity(), position.getAveragePrice());

        } catch (Exception e) {
            log.error("Error updating position", e);
        }
    }

    /**
     * Calculate new average price
     */
    private BigDecimal calculateNewAverage(BigDecimal oldAvg, int oldQty,
                                           BigDecimal newPrice, int newQty) {
        if (oldQty == 0) return newPrice;

        BigDecimal totalCost = oldAvg.multiply(new BigDecimal(oldQty))
                .add(newPrice.multiply(new BigDecimal(newQty)));
        return totalCost.divide(new BigDecimal(oldQty + newQty), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Cancel an order
     */
    @Transactional
    public boolean cancelOrder(String orderId) {
        try {
            String token = tokenManager.getValidToken();

            String requestBody = "{\"variety\":\"NORMAL\",\"orderid\":\"" + orderId + "\"}";

            log.info("Cancelling order: {}", orderId);

            String response = webClient.post()
                    .uri(properties.getApi().getCancelOrder())
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("X-UserType", "USER")
                    .header("X-SourceID", "WEB")
                    .header("X-ClientLocalIP", "192.168.1.1")
                    .header("X-ClientPublicIP", "106.193.147.98")
                    .header("X-MACAddress", "fe80::216e:6507:4b90:3719")
                    .header("X-PrivateKey", properties.getApi().getKey())
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // Update order status in database
            tradeOrderRepository.findByOrderId(orderId).ifPresent(order -> {
                order.setStatus("CANCELLED");
                order.setUpdateTime(LocalDateTime.now());
                tradeOrderRepository.save(order);
            });

            log.info("✅ Order cancelled successfully: {}", orderId);
            return true;

        } catch (Exception e) {
            log.error("Exception while cancelling order", e);
            return false;
        }
    }

    /**
     * Inner class to hold order status result
     */
    private static class OrderStatusResult {
        String status;
        BigDecimal averagePrice;
        int filledQuantity;
        BigDecimal triggerPrice;
        String transactionType;
    }
}