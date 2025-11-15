package nst.siddhi.angelone.domain.equity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import nst.siddhi.angelone.init.Nst;
import nst.siddhi.angelone.model.Equity;
import org.springframework.data.mongodb.core.mapping.Document;


@JsonIgnoreProperties(ignoreUnknown = true)
@Document(collection = "Reliance")
public class Reliance extends Equity {

    public String exp = Nst.equityExpiryDate;
}
