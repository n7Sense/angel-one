package nst.siddhi.angelone.domain.sql;

import jakarta.persistence.*;
import lombok.Data;
import nst.siddhi.angelone.init.Nst;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "Airtel")
public class Airtel implements Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public int id;

    public int md = Nst.md;
    public long tsm = System.currentTimeMillis();
    public String date = LocalDateTime.now().toLocalDate().toString();
    public String time;

    public double ltp;
    
    public int bo;
    public double bp;
    public int bq;

    public int so;
    public double sp;
    public int sq;

    public String symbol;
    public long tsInMillis;


}
