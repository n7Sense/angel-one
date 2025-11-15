package nst.siddhi.angelone.domain.sql;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trade_positions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TradePosition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String tradingSymbol;

    @Column(nullable = false)
    private String symbolToken;

    @Column(nullable = false)
    private String exchange;

    @Column(nullable = false)
    private String productType; // MIS, NRML

    @Column(nullable = false)
    private Integer netQuantity; // Positive for BUY, Negative for SELL

    @Column(nullable = false)
    private BigDecimal averagePrice;

    private BigDecimal ltp; // Last traded price

    private BigDecimal pnl; // Profit and Loss

    private BigDecimal pnlPercentage;

    @Column(nullable = false)
    private LocalDateTime entryTime;

    private LocalDateTime exitTime;

    @Column(nullable = false)
    private String status; // OPEN, CLOSED

    private LocalDateTime lastUpdated;
}
