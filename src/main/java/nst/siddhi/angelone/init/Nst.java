package nst.siddhi.angelone.init;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class Nst {

    public static final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm:ss");

    private static final LocalDate today = LocalDate.now();

    public static final int md = today.getDayOfMonth();

    public static String nifty50CurrentExpiryDate, bankNiftyCurrentExpiryDate, finNiftyCurrentExpiryDate, midCapCurrentExpiryDate, bseCurrentExpiryDate, next50CurrentExpiryDate, equityExpiryDate;

    public static int nfIdx = 0, bnIdx = 0, midIdx = 0, finIdx = 0, bseIdx = 0, nxIdx = 0, hdfcIdx = 0, iciciIdx = 0, relianceIdx = 0, airtelIdx = 0, infosysIdx = 0, tcsIdx = 0, sbiIdx = 0, bajajIdx = 0;
    public static int nfL = 0, midL = 0, finL = 0, bseL = 0, nxL = 0, relianceL = 0, airtelL = 0, infosysL = 0, tcsL = 0, sbiL = 0, bajajL = 0;
    public static int nfLivePrice = 0, midLivePrice = 0, finLivePrice = 0, bseLivePrice = 0, nxLivePrice = 0, relianceLivePrice = 0, airtelLivePrice = 0, infosysLivePrice = 0, tcsLivePrice = 0, sbiLivePrice = 0, bajajLivePrice = 0;
    public static int bnL = 0, hdfcL, iciciL;
    public static int bnLivePrice, hdfcLivePrice, iciciLivePrice;
    public static List<Integer> dateList = null;

    public static int nfID = 0, bnID = 0, midID = 0, finID = 0, bseID = 0, nxID = 0, hdfcID = 0, iciciID = 0, relianceID = 0, airtelID = 0, infosysID = 0, tcsID = 0, bajajID = 0, sbiID = 0;
    public static int nfStrike = 0, bnStrike = 0, midStrike = 0, finStrike = 0, bseStrike = 0, nxStrike = 0;
    public static int hdfcStrike = 0, iciciStrike = 0, relianceStrike = 0, airtelStrike = 0, infosysStrike = 0, tcsStrike = 0, sbiStrike = 0, bajajStrike = 0;

    //public static volatile boolean nfSubscribers = false;

    public static final String[] HINDI_DAYS = {
            "रविवार", "सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"
    };

    public static volatile double hdfcLtp = 0.0D;
    public static volatile double iciciLtp = 0.0D;
    public static volatile double relianceltp = 0.0D;
    public static volatile double infosysLtp = 0.0D;
    public static volatile double airtelLtp = 0.0D;
    public static volatile double tcsLtp = 0.0D;
    public static volatile double bajajLtp = 0.0D;
    public static volatile double sbiLtp = 0.0D;

    // Add these fields to existing Nst.java

// ==================== COMMODITY FIELDS ====================

    // Commodity Expiry Dates (Separate for each commodity)
    public static String mcxExpiryDate;
    public static String goldExpiryDate;
    public static String goldMiniExpiryDate;
    public static String crudeOilExpiryDate;
    public static String crudeOilMiniExpiryDate;
    public static String natGasExpiryDate;
    public static String natGasMiniExpiryDate;

    // Commodity Indexes
    public static int mcxIdx = 0;
    public static int goldIdx = 0;
    public static int goldMiniIdx = 0;
    public static int crudeOilIdx = 0;
    public static int crudeOilMiniIdx = 0;
    public static int natGasIdx = 0;
    public static int natGasMiniIdx = 0;

    // Commodity List Sizes
    public static int mcxL = 0;
    public static int goldL = 0;
    public static int goldMiniL = 0;
    public static int crudeOilL = 0;
    public static int crudeOilMiniL = 0;
    public static int natGasL = 0;
    public static int natGasMiniL = 0;

    // Commodity Live Prices
    public static int mcxLivePrice = 0;
    public static int goldLivePrice = 0;
    public static int goldMiniLivePrice = 0;
    public static int crudeOilLivePrice = 0;
    public static int crudeOilMiniLivePrice = 0;
    public static int natGasLivePrice = 0;
    public static int natGasMiniLivePrice = 0;

    // Commodity Strike Prices
    public static int mcxStrike = 0;
    public static int goldStrike = 0;
    public static int goldMiniStrike = 0;
    public static int crudeOilStrike = 0;
    public static int crudeOilMiniStrike = 0;
    public static int natGasStrike = 0;
    public static int natGasMiniStrike = 0;

    // Commodity IDs
    public static int mcxID = 0;
    public static int goldID = 0;
    public static int goldMiniID = 0;
    public static int crudeOilID = 0;
    public static int crudeOilMiniID = 0;
    public static int natGasID = 0;
    public static int natGasMiniID = 0;

    // Commodity Live LTP (volatile for real-time updates)
    public static volatile double mcxLtp = 0.0;
    public static volatile double goldLtp = 0.0;
    public static volatile double goldMiniLtp = 0.0;
    public static volatile double crudeOilLtp = 0.0;
    public static volatile double crudeOilMiniLtp = 0.0;
    public static volatile double natGasLtp = 0.0;
    public static volatile double natGasMiniLtp = 0.0;
}
