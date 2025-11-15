package nst.siddhi.angelone.model;

import lombok.Data;
import nst.siddhi.angelone.domain.*;
import nst.siddhi.angelone.init.Nst;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;

@Data
public class Commodity implements SupResAnalysis {

    @Id
    private String id;
    @Indexed
    public int md = Nst.md;
    public long tsm = System.currentTimeMillis();
    public String date = LocalDateTime.now().toLocalDate().toString();
    public String time = LocalDateTime.now().format(Nst.timeFormatter);
    int maxOpenInterest;
    public Oc optionChain;
    public LivePrice livePrice;
    public int idx;
    public int dataSize;
    public int strike;
    public Dim dim = new Dim();
    public TopValue topValue = new TopValue();
    public High5 high5 = new High5();

    /**
     * @ dataSizeOfTheDay
     * This variable is only used at the time of Data-Analysis
     * when custom data get loaded by Month and Date
     */
    public int dataSizeOfTheDay;

    // ===== Implement interface methods =====

    @Override
    public double livePriceIndex() {
        return livePrice.value;
    }

    @Override
    public double livePriceEquity() {
        return livePrice.ltp;
    }

    @Override
    public double livePriceCommodity() {
        return livePrice.ltp;
    }

    @Override
    public long tsm() {
        return tsm;
    }

    @Override
    public TopValue topValue() {
        return topValue;
    }

    @Override
    public Oc oc() {
        return optionChain;
    }

    @Override
    public Dim getDimension() {
        return dim;
    }

}
