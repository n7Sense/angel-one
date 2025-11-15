package nst.siddhi.angelone.service;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.config.AngelOneProperties;
import nst.siddhi.angelone.domain.sql.TradePosition;
import nst.siddhi.angelone.dto.PositionResponse;
import nst.siddhi.angelone.repository.TradePositionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class PositionService {

    private final WebClient webClient;
    private final AngelOneProperties properties;
    private final AngelOneAuthService authService;
    private final TradePositionRepository positionRepository;

    public PositionService(WebClient webClient,
                           AngelOneProperties properties,
                           AngelOneAuthService authService,
                           TradePositionRepository positionRepository) {
        this.webClient = webClient;
        this.properties = properties;
        this.authService = authService;
        this.positionRepository = positionRepository;
    }

    /**
     * Fetch positions from AngelOne and sync with database
     */
    @Transactional
    public List<TradePosition> syncPositions() {
        try {
            if (!authService.isLoggedIn()) {
                authService.login();
            }

            log.info("Fetching positions from AngelOne...");

            PositionResponse response = webClient.get()
                    .uri(properties.getApi().getPosition())
                    .header("Authorization", "Bearer " + authService.getJwtToken())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("X-UserType", "USER")
                    .header("X-SourceID", "WEB")
                    .header("X-ClientLocalIP", "192.168.1.1")
                    .header("X-ClientPublicIP", "106.193.147.98")
                    .header("X-MACAddress", "fe80::216e:6507:4b90:3719")
                    .header("X-PrivateKey", properties.getApi().getKey())
                    .retrieve()
                    .bodyToMono(PositionResponse.class)
                    .block();

            if (response != null && "true".equalsIgnoreCase(response.getStatus())) {
                List<PositionResponse.PositionData> positions = response.getData();

                for (PositionResponse.PositionData posData : positions) {
                    // Only process non-zero positions
                    if (posData.getNetqty() != null && posData.getNetqty() != 0) {
                        updateOrCreatePosition(posData);
                    }
                }

                log.info("Successfully synced {} positions", positions.size());
            }

            return positionRepository.findOpenPositions();

        } catch (Exception e) {
            log.error("Exception while syncing positions", e);
            return positionRepository.findOpenPositions();
        }
    }

    /**
     * Update or create position in database
     */
    private void updateOrCreatePosition(PositionResponse.PositionData posData) {
        TradePosition position = positionRepository
                .findByTradingSymbol(posData.getTradingsymbol())
                .orElse(new TradePosition());

        boolean isNew = position.getId() == null;

        position.setTradingSymbol(posData.getTradingsymbol());
        position.setSymbolToken(posData.getSymboltoken());
        position.setExchange(posData.getExchange());
        position.setProductType(posData.getProducttype());
        position.setNetQuantity(posData.getNetqty());

        // Calculate average price
        if (posData.getNetqty() > 0) {
            position.setAveragePrice(posData.getBuyavgprice());
        } else {
            position.setAveragePrice(posData.getSellavgprice());
        }

        position.setLtp(posData.getLtp());
        position.setPnl(posData.getPnl());

        // Calculate P&L percentage
        if (position.getAveragePrice() != null &&
                position.getAveragePrice().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal pnlPercent = position.getPnl()
                    .divide(position.getAveragePrice().multiply(
                                    new BigDecimal(Math.abs(position.getNetQuantity()))),
                            4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            position.setPnlPercentage(pnlPercent);
        }

        if (isNew) {
            position.setEntryTime(LocalDateTime.now());
        }

        position.setStatus("OPEN");
        position.setLastUpdated(LocalDateTime.now());

        positionRepository.save(position);
    }

    /**
     * Get all open positions
     */
    public List<TradePosition> getOpenPositions() {
        return positionRepository.findOpenPositions();
    }

    /**
     * Mark position as closed
     */
    @Transactional
    public void closePosition(String tradingSymbol) {
        positionRepository.findByTradingSymbol(tradingSymbol).ifPresent(position -> {
            position.setStatus("CLOSED");
            position.setExitTime(LocalDateTime.now());
            positionRepository.save(position);
            log.info("Position closed: {}", tradingSymbol);
        });
    }
}