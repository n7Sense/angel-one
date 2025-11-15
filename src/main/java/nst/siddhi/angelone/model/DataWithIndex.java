package nst.siddhi.angelone.model;

public class DataWithIndex {

    public long value;
    public int index;
    public int strike;

    public DataWithIndex(int index, long value, int strike) {
        this.value = value;
        this.index = index;
        this.strike = strike;
    }

    public long getValue() {
        return value;
    }

    public void setValue(long value) {
        this.value = value;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int getStrike() {
        return strike;
    }

    public void setStrike(int strike) {
        this.strike = strike;
    }
}
