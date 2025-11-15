package nst.siddhi.angelone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MasterDataStatusDTO {
    private boolean dataExists;
    private long totalContracts;
    private long niftyOptionsCount;
    private long bankNiftyOptionsCount;
    private long finNiftyOptionsCount;
    private List<LocalDate> niftyExpiries;
    private String lastUpdated;
    private String message;
}