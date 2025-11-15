package nst.siddhi.angelone.domain.equity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import nst.siddhi.angelone.init.Nst;
import nst.siddhi.angelone.model.Equity;
import org.springframework.data.mongodb.core.mapping.Document;


@JsonIgnoreProperties(ignoreUnknown = true)
@Document(collection = "Infosys")
public class Infosys extends Equity {

    public String exp = Nst.equityExpiryDate;
}
