package nst.siddhi.angelone.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Exp {

    public String[] expiryDates;
    public String currentExpiry;
    public int expiryLotSize;

}
