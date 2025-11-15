package nst.siddhi.angelone.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Dim {

    public long ceVol;
    public long ceOi;
    public long ceCOi;
    public long ceTBQ;
    public long ceTSQ;

    public long peVol;
    public long peOi;
    public long peCOi;
    public long peTBQ;
    public long peTSQ;

    public long ceUpVol;
    public long ceUpOi;
    public long ceUpCOi;
    public long ceUpTBQ;
    public long ceUpTSQ;

    public long peUpVol;
    public long peUpOi;
    public long peUpCOi;
    public long peUpTBQ;
    public long peUpTSQ;

    public long ceDwnVol;
    public long ceDwnOi;
    public long ceDwnCOi;
    public long ceDwnTBQ;
    public long ceDwnTSQ;

    public long peDwnVol;
    public long peDwnOi;
    public long peDwnCOi;
    public long peDwnTBQ;
    public long peDwnTSQ;
}
