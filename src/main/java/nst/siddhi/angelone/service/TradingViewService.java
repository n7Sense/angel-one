package nst.siddhi.angelone.service;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.domain.sql.TradeOrder;
import nst.siddhi.angelone.domain.sql.TradePosition;
import nst.siddhi.angelone.repository.TradeOrderRepository;
import nst.siddhi.angelone.repository.TradePositionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TradingViewService {

    private final TradeOrderRepository orderRepository;
    private final TradePositionRepository positionRepository;
    private final MarketDataService marketDataService;

    public TradingViewService(TradeOrderRepository orderRepository,
                              TradePositionRepository positionRepository,
                              MarketDataService marketDataService) {
        this.orderRepository = orderRepository;
        this.positionRepository = positionRepository;
        this.marketDataService = marketDataService;
    }

    /**
     * Get all open orders from database
     */
    public List<TradeOrder> getOpenOrders() {
        try {
            List<TradeOrder> openOrders = orderRepository.findByStatus("OPEN");
            log.info("Fetched {} open orders", openOrders.size());
            return openOrders;
        } catch (Exception e) {
            log.error("Error fetching open orders", e);
            return new ArrayList<>();
        }
    }

    /**
     * Get order history (executed, rejected, cancelled)
     */
    public List<TradeOrder> getOrderHistory() {
        try {
            List<TradeOrder> allOrders = orderRepository.findAllByOrderByOrderTimeDesc();

            // Filter for completed statuses
            List<TradeOrder> history = allOrders.stream()
                    .filter(order ->
                            "COMPLETE".equalsIgnoreCase(order.getStatus()) ||
                                    "REJECTED".equalsIgnoreCase(order.getStatus()) ||
                                    "CANCELLED".equalsIgnoreCase(order.getStatus())
                    )
                    .collect(Collectors.toList());

            log.info("Fetched {} historical orders", history.size());
            return history;

        } catch (Exception e) {
            log.error("Error fetching order history", e);
            return new ArrayList<>();
        }
    }

    /**
     * Get today's orders only
     */
    public List<TradeOrder> getTodayOrders() {
        try {
            List<TradeOrder> todayOrders = orderRepository.findTodayOrders();
            log.info("Fetched {} today's orders", todayOrders.size());
            return todayOrders;
        } catch (Exception e) {
            log.error("Error fetching today's orders", e);
            return new ArrayList<>();
        }
    }

    /**
     * Get positions with live P&L calculation
     */
    public List<PositionWithPnL> getPositions() {
        try {
            List<TradePosition> positions = positionRepository.findOpenPositions();
            List<PositionWithPnL> positionsWithPnL = new ArrayList<>();

            for (TradePosition position : positions) {
                PositionWithPnL positionPnL = new PositionWithPnL();
                positionPnL.position = position;

                // Get current LTP
                BigDecimal ltp = marketDataService.getLTP(
                        position.getExchange(),
                        position.getSymbolToken(),
                        position.getTradingSymbol()
                );

                if (ltp != null) {
                    position.setLtp(ltp);

                    // Calculate P&L
                    // P&L = (LTP - Average Price) × Quantity
                    BigDecimal pnl = ltp.subtract(position.getAveragePrice())
                            .multiply(new BigDecimal(Math.abs(position.getNetQuantity())));

                    // If short position (negative qty), reverse P&L
                    if (position.getNetQuantity() < 0) {
                        pnl = pnl.negate();
                    }

                    position.setPnl(pnl);

                    // Calculate P&L percentage
                    if (position.getAveragePrice().compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal pnlPercent = pnl
                                .divide(position.getAveragePrice()
                                                .multiply(new BigDecimal(Math.abs(position.getNetQuantity()))),
                                        4, BigDecimal.ROUND_HALF_UP)
                                .multiply(new BigDecimal("100"));
                        position.setPnlPercentage(pnlPercent);
                    }

                    positionPnL.ltp = ltp;
                    positionPnL.pnl = pnl;
                    positionPnL.pnlPercentage = position.getPnlPercentage();
                }

                positionsWithPnL.add(positionPnL);
            }

            log.info("Fetched {} positions with P&L", positionsWithPnL.size());
            return positionsWithPnL;

        } catch (Exception e) {
            log.error("Error fetching positions", e);
            return new ArrayList<>();
        }
    }

    /**
     * Get total P&L summary
     */
    public PnLSummary getPnLSummary() {
        try {
            List<PositionWithPnL> positions = getPositions();

            PnLSummary summary = new PnLSummary();
            summary.totalPositions = positions.size();
            summary.totalPnl = BigDecimal.ZERO;
            summary.realizedPnl = BigDecimal.ZERO;
            summary.unrealizedPnl = BigDecimal.ZERO;

            for (PositionWithPnL pos : positions) {
                if (pos.pnl != null) {
                    summary.unrealizedPnl = summary.unrealizedPnl.add(pos.pnl);
                    summary.totalPnl = summary.totalPnl.add(pos.pnl);

                    if (pos.pnl.compareTo(BigDecimal.ZERO) > 0) {
                        summary.profitablePositions++;
                    } else if (pos.pnl.compareTo(BigDecimal.ZERO) < 0) {
                        summary.losingPositions++;
                    }
                }
            }

            return summary;

        } catch (Exception e) {
            log.error("Error calculating P&L summary", e);
            return new PnLSummary();
        }
    }

    /**
     * DTO for Position with P&L
     */
    public static class PositionWithPnL {
        public TradePosition position;
        public BigDecimal ltp;
        public BigDecimal pnl;
        public BigDecimal pnlPercentage;
    }

    /**
     * DTO for P&L Summary
     */
    public static class PnLSummary {
        public int totalPositions;
        public int profitablePositions;
        public int losingPositions;
        public BigDecimal totalPnl = BigDecimal.ZERO;
        public BigDecimal realizedPnl = BigDecimal.ZERO;
        public BigDecimal unrealizedPnl = BigDecimal.ZERO;
    }
}