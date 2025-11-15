package nst.siddhi.angelone.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StrikeOptionDTO {
    private Integer strike;
    private String tradingSymbol;
    private String symbolToken;
    private BigDecimal ltp;
    private String optionType; // CE or PE
    private Integer lotSize;
}