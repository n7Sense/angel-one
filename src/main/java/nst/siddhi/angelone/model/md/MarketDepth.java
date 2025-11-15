package nst.siddhi.angelone.model.md;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import nst.siddhi.angelone.init.Nst;

import java.time.LocalDateTime;

@Data
public class MarketDepth {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public String id;

    public int md = Nst.md;
    public long tsm = System.currentTimeMillis();
    public String date = LocalDateTime.now().toLocalDate().toString();
    public String time;

    public BuyBook buyBook;
    public SellBook sellBook;
    public String symbol;
    public long tsInMillis;
    public String type;
}
