package nst.siddhi.angelone.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Ocs {

    public int strikePrice;
    public Call callOption;
    public Put putOption;
    public long volVeg;

    public Ocs() {
        this.strikePrice = 0;
        this.callOption = new Call();
        this.putOption = new Put();
    }
}
