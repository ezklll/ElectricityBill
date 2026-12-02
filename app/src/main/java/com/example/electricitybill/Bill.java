package com.example.electricitybill;

import java.util.Locale;

public class Bill {
    int id, monthIndex, units, rebate;
    String month;
    double total, finalCost;

    static double calculateTotal(int units) {
        if (units <= 200) return units * 0.218;
        if (units <= 300) return 200 * 0.218 + (units - 200) * 0.334;
        if (units <= 600) return 200 * 0.218 + 100 * 0.334 + (units - 300) * 0.516;
        return 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (units - 600) * 0.546;
    }

    static double calculateFinal(double total, int rebate) {
        return total - (total * rebate / 100.0);
    }

    static String money(double value) {
        return String.format(Locale.US, "RM %.2f", value);
    }

    // Text shown in the ListView: month and final cost only
    @Override
    public String toString() {
        return month + "  -  " + money(finalCost);
    }
}