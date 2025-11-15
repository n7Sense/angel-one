package nst.siddhi.angelone.domain.sql;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trade_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TradeOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String orderId; // AngelOne order ID

    @Column(nullable = false)
    private String tradingSymbol;

    @Column(nullable = false)
    private String symbolToken;

    @Column(nullable = false)
    private String exchange;

    @Column(nullable = false)
    private String transactionType; // BUY, SELL

    @Column(nullable = false)
    private String orderType; // MARKET, LIMIT, STOPLOSS_LIMIT, STOPLOSS_MARKET

    @Column(nullable = false)
    private String productType; // MIS, NRML, CNC

    @Column(nullable = false)
    private Integer quantity;

    private BigDecimal price; // For LIMIT orders

    private BigDecimal triggerPrice; // For STOPLOSS orders

    @Column(nullable = false)
    private String duration; // DAY, IOC

    @Column(nullable = false)
    private String status; // PENDING, OPEN, COMPLETE, REJECTED, CANCELLED

    private BigDecimal averagePrice;

    private Integer filledQuantity;

    private String rejectReason;

    @Column(nullable = false)
    private LocalDateTime orderTime;

    private LocalDateTime updateTime;

    @Column(length = 1000)
    private String remarks;
}
