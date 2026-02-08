package com.bishe.emergency.algorithm;

import java.math.BigDecimal;

/**
 * 璺濈璁＄畻宸ュ叿绫?
 * 浣跨敤 Haversine 鍏紡璁＄畻涓ょ偣闂寸殑鍦拌〃璺濈
 */
public class DistanceCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * 璁＄畻涓や釜缁忕含搴︾偣涔嬮棿鐨勮窛绂伙紙鍏噷锛?
     */
    public static double calculateDistance(BigDecimal lat1, BigDecimal lon1,
            BigDecimal lat2, BigDecimal lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return 0;
        }
        return calculateDistance(
                lat1.doubleValue(), lon1.doubleValue(),
                lat2.doubleValue(), lon2.doubleValue());
    }

    /**
     * 浣跨敤 Haversine 鍏紡璁＄畻涓ょ偣闂寸殑璺濈
     */
    public static double calculateDistance(double lat1, double lon1,
            double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}
