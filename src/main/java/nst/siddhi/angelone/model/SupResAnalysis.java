package nst.siddhi.angelone.model;

import nst.siddhi.angelone.domain.Dim;
import nst.siddhi.angelone.domain.Oc;
import nst.siddhi.angelone.domain.TopValue;

public interface SupResAnalysis {

    double livePriceEquity();

    double livePriceCommodity();

    double livePriceIndex();

    long tsm();

    TopValue topValue();

    Oc oc();

    Dim getDimension();
}
