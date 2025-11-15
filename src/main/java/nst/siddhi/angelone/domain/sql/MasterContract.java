package nst.siddhi.angelone.domain.sql;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "master_contracts", indexes = {
        @Index(name = "idx_symbol", columnList = "symbol"),
        @Index(name = "idx_trading_symbol", columnList = "tradingSymbol"),
        @Index(name = "idx_token", columnList = "token"),
        @Index(name = "idx_name", columnList = "name"),
        @Index(name = "idx_strike_expiry", columnList = "strike,expiry")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MasterContract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private String symbol;

    @Column(nullable = false)
    private String tradingSymbol;

    @Column(nullable = false)
    private String name;

    @Column(length = 20)
    private String expiry;  // Format: "06NOV2024" or "ddMMMyyyy"

    private BigDecimal strike;

    private BigDecimal lotSize;

    @Column(nullable = false)
    private String instrumentType; // OPTIDX, FUTIDX, etc.

    @Column(nullable = false)
    private String exchange; // NFO, NSE, BSE, etc.

    private BigDecimal tickSize;

    private String optionType; // CE, PE, XX
}