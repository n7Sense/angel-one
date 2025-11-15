package nst.siddhi.angelone.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Data
@Document(collection = "IDX")
public class Idx {

    @Id
    private String id;
    public int md;
    public int nfIdx;
    public int bnIdx;
    public int finIdx;
    public int midIdx;
    public int bseIdx;
    public int nxIdx;
    public int hdfcIdx;
    public int iciciIdx;
    public int relianceIdx;
    public int airtelIdx;
    public int infosysIdx;

    public int nfStrike;
    public int bnStrike;
    public int finStrike;
    public int midStrike;
    public int bseStrike;
    public int nxStrike;
    public int hdfcStrike;
    public int iciciStrike;
    public int relianceStrike;
    public int airtelStrike;
    public int infosysStrike;

}
