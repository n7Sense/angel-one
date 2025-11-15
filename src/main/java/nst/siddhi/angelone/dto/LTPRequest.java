package nst.siddhi.angelone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class LTPRequest {
    private String exchange;
    private String symboltoken;
    private String tradingsymbol;
}