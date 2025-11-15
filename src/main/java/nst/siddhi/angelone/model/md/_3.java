package nst.siddhi.angelone.model.md;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import nst.siddhi.angelone.model.BidAsk;
import org.springframework.data.mongodb.core.mapping.Document;

@JsonIgnoreProperties(ignoreUnknown = true)
@Document(collection = "3")
public class _3 extends BidAsk {

}
