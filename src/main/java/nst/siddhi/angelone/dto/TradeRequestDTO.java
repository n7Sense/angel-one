package nst.siddhi.angelone.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TradeRequestDTO {
    private Integer strike;
    private String optionType; // CALL or PUT
    private String transactionType; // BUY or SELL
    private String orderType; // MARKET or LIMIT
    private BigDecimal limitPrice; // Only for LIMIT orders
    private Integer quantity = 1; // Default 1 lot
    private BigDecimal ltp;
}