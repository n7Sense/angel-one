package nst.siddhi.angelone.model;

import lombok.Data;
import nst.siddhi.angelone.init.Nst;

@Data
public class BidAsk {

    public int md = Nst.md;
    public long tsm = System.currentTimeMillis();
    public int orderCount;
    public double price;
    public int qty;
}
