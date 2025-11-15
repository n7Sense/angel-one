package nst.siddhi.angelone.domain.md;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import nst.siddhi.angelone.init.Nst;
import nst.siddhi.angelone.model.md.MarketDepth;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "HDFC")
public class HDFC extends MarketDepth implements Cloneable {


    public double ltp = Nst.hdfcLtp;

    @Override
    public List<nst.siddhi.angelone.domain.sql.HDFC> clone() {
        //List<nst.siddhi.angelone.domain.sql.HDFC> cloneList = (List<nst.siddhi.angelone.domain.sql.HDFC>) super.clone();

        List<nst.siddhi.angelone.domain.sql.HDFC> cloneList = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            nst.siddhi.angelone.domain.sql.HDFC clone = new nst.siddhi.angelone.domain.sql.HDFC();

            clone.setLtp(ltp);
            clone.setMd(this.getMd());
            clone.setTsm(this.getTsm());
            clone.setTime(this.getTime());
            clone.setSymbol(this.getSymbol());
            clone.setTsInMillis(this.getTsInMillis());

            switch (i) {
                case 0 -> {
                    clone.setBo(this.buyBook._1.orderCount);
                    clone.setBp(this.buyBook._1.price);
                    clone.setBq(this.buyBook._1.qty);

                    clone.setSo(this.sellBook._1.orderCount);
                    clone.setSp(this.sellBook._1.price);
                    clone.setSq(this.sellBook._1.qty);
                }
                case 1 -> {
                    clone.setBo(this.buyBook._2.orderCount);
                    clone.setBp(this.buyBook._2.price);
                    clone.setBq(this.buyBook._2.qty);

                    clone.setSo(this.sellBook._2.orderCount);
                    clone.setSp(this.sellBook._2.price);
                    clone.setSq(this.sellBook._2.qty);
                }
                case 2 -> {
                    clone.setBo(this.buyBook._3.orderCount);
                    clone.setBp(this.buyBook._3.price);
                    clone.setBq(this.buyBook._3.qty);

                    clone.setSo(this.sellBook._3.orderCount);
                    clone.setSp(this.sellBook._3.price);
                    clone.setSq(this.sellBook._3.qty);
                }
                case 3 -> {
                    clone.setBo(this.buyBook._4.orderCount);
                    clone.setBp(this.buyBook._4.price);
                    clone.setBq(this.buyBook._4.qty);

                    clone.setSo(this.sellBook._4.orderCount);
                    clone.setSp(this.sellBook._4.price);
                    clone.setSq(this.sellBook._4.qty);
                }
                case 4 -> {
                    clone.setBo(this.buyBook._5.orderCount);
                    clone.setBp(this.buyBook._5.price);
                    clone.setBq(this.buyBook._5.qty);

                    clone.setSo(this.sellBook._5.orderCount);
                    clone.setSp(this.sellBook._5.price);
                    clone.setSq(this.sellBook._5.qty);
                }
            }

            cloneList.add(clone);

        }
        return cloneList;
    }
}
