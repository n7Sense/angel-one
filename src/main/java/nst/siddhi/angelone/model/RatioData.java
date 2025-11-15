package nst.siddhi.angelone.model;


import com.fasterxml.jackson.annotation.JsonProperty;

public class RatioData {

    @JsonProperty("tsm")
    private Long tsm;

    @JsonProperty("ratio")
    private Double ratio;

    public RatioData() {}

    public RatioData(Long tsm, Double ratio) {
        this.tsm = tsm;
        this.ratio = ratio;
    }

    // Getters and Setters
    public Long getTsm() {
        return tsm;
    }

    public void setTsm(Long tsm) {
        this.tsm = tsm;
    }

    public Double getRatio() {
        return ratio;
    }

    public void setRatio(Double ratio) {
        this.ratio = ratio;
    }

    @Override
    public String toString() {
        return "RatioData{" +
                "tsm=" + tsm +
                ", ratio=" + ratio +
                '}';
    }
}