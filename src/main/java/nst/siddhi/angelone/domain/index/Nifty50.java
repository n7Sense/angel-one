package nst.siddhi.angelone.domain.index;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import nst.siddhi.angelone.init.Nst;
import nst.siddhi.angelone.model.Equity;
import org.springframework.data.mongodb.core.mapping.Document;

@JsonIgnoreProperties(ignoreUnknown = true)
@Document(collection = "Nifty50")
public class Nifty50 extends Equity {

    public String exp = Nst.nifty50CurrentExpiryDate;
}
