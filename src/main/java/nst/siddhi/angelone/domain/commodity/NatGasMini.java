package nst.siddhi.angelone.domain.commodity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import nst.siddhi.angelone.init.Nst;
import nst.siddhi.angelone.model.Commodity;
import org.springframework.data.mongodb.core.mapping.Document;

@JsonIgnoreProperties(ignoreUnknown = true)
@Document(collection = "NatGasMini")
public class NatGasMini extends Commodity {
    public String exp = Nst.natGasMiniExpiryDate;
}
