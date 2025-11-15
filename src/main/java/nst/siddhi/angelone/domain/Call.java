package nst.siddhi.angelone.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Call {

    public double ltp = 0;
    public double dayChange = 0;
    public double dayChangePerc = 0;
    public double lowPriceRange = 0;
    public double highPriceRange = 0;
    public double lowTradeRange = 0;
    public double highTradeRange = 0;
    public long volume = 0;
    public long totalVolume = 0;
    public long openInterest = 0;
    public long changeOI = 0;
    public long currIncChangeOI = 0;
    public long prevOpenInterest = 0;
    public long totalBuyQty = 0;
    public long totalSellQty = 0;

    public Call() {
        this.ltp = 0;
        this.dayChange = 0;
        this.dayChangePerc = 0;
        this.lowPriceRange = 0;
        this.highPriceRange = 0;
        this.lowTradeRange = 0;
        this.highTradeRange = 0;
        this.volume = 0;
        this.totalVolume = 0;
        this.openInterest = 0;
        this.changeOI = 0;
        this.currIncChangeOI = 0;
        this.prevOpenInterest = 0;
        this.totalBuyQty = 0;
        this.totalSellQty = 0;
    }
}
