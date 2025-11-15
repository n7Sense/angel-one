package nst.siddhi.angelone.model;


import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Configuration class for commodity-specific data
 */

@Data
@AllArgsConstructor
public class CommodityConfig {
    private int index;
    private int size;
    private double ltp;
    private String expiryDate;
}
