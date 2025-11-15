package nst.siddhi.angelone.domain.equity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import nst.siddhi.angelone.init.Nst;
import nst.siddhi.angelone.model.Equity;
import org.springframework.data.mongodb.core.mapping.Document;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "Bajaj")
public class Bajaj extends Equity {

    public String exp = Nst.equityExpiryDate;
}
