package nst.siddhi.angelone.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PositionResponse {
    private String status;
    private String message;
    private String errorcode;
    private java.util.List<PositionData> data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PositionData {
        private String exchange;
        private String symboltoken;
        private String producttype;
        private String tradingsymbol;
        private String symbolname;
        private String instrumenttype;
        private String priceden;
        private String pricenum;
        private String genden;
        private String gennum;
        private String precision;
        private String multiplier;
        private String boardlotsize;
        private Integer netqty;
        private Integer buyqty;
        private Integer sellqty;
        private BigDecimal buyavgprice;
        private BigDecimal sellavgprice;
        private BigDecimal netvalue;
        private BigDecimal totalbuyvalue;
        private BigDecimal totalsellvalue;
        private BigDecimal cfbuyqty;
        private BigDecimal cfsellqty;
        private BigDecimal cfbuyamount;
        private BigDecimal cfsellamount;
        private BigDecimal avgnetprice;
        private BigDecimal netprice;
        private BigDecimal buyavgprice1;
        private BigDecimal sellavgprice1;
        private BigDecimal ltp;
        private BigDecimal close;
        private BigDecimal unrealised;
        private BigDecimal realised;
        private BigDecimal pnl;
        private BigDecimal pnlpercentage;
    }
}