package nst.siddhi.angelone.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FLP {

    public String symbol;
    public double ltp;
    public double dayChange;
    public double dayChangec;
    public double lowPriceRange;
    public double highPriceRange;
    public int volume;
    public double lowTradeRange;
    public double highTradeRange;
    public double openInterest;
    public double prevOpenInterest;
    public int oiDayChange;
    public double oiDayChangec;
}
