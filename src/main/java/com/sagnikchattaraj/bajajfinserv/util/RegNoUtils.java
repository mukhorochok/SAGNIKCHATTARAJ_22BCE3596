package com.sagnikchattaraj.bajajfinserv.util;

public class RegNoUtils {
    public static int lastTwoDigits(String regNo) {
        if (regNo == null || regNo.isBlank()) return 0;
        String digits = regNo.replaceAll("\\D", "");
        if (digits.length() < 2) {
            return Integer.parseInt(digits);
        }
        String last2 = digits.substring(digits.length() - 2);
        return Integer.parseInt(last2);
    }
}
