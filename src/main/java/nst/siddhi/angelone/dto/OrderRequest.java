package nst.siddhi.angelone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Order Request
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {
    private String variety = "NORMAL";
    private String tradingsymbol;
    private String symboltoken;
    private String transactiontype; // BUY, SELL
    private String exchange;
    private String ordertype; // MARKET, LIMIT, STOPLOSS_LIMIT, STOPLOSS_MARKET
    private String producttype; // MIS, NRML, CNC
    private String duration = "DAY";
    private String price = "0";
    private String squareoff = "0";
    private String stoploss = "0";
    private String quantity;
}
