package nst.siddhi.angelone.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
@AllArgsConstructor
public class StockData {
    private Map<String, StockInfo> indices;
    private Map<String, StockInfo> equities;
    private Map<String, StockInfo> commodity;

}
