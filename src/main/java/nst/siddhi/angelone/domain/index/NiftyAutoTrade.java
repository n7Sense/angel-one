package nst.siddhi.angelone.domain.index;

import lombok.Data;
import nst.siddhi.angelone.init.Nst;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "NF_AUTO_TRADE")
public class NiftyAutoTrade {

    @Id
    private String id;
    public int md = Nst.md;

    public int tradeId;
    public String type;
    public String buyDate = LocalDateTime.now().toLocalDate().toString();
    public String sellDate;
    public String entryTime;
    public String exitTime;
    public float buyPrice;
    public float sellPrice;
    public int tradeStatus;
    public int entryNiftyIndex;
    public int exitNiftyIndex;
    public float pnl;
}
