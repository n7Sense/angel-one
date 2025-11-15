package nst.siddhi.angelone.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class StockInfo {
    private double value;
    private long resistance;
    private long support;
    private String symbol;

    public StockInfo(double value, long resistance, long support, String symbol) {
        this.value = value;
        this.resistance = resistance;
        this.support = support;
        this.symbol = symbol;
    }
}
