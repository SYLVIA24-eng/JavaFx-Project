package com.example.slivia;

public class BillCalculator {

    public static double calculateBill(double kwhUsed) {
        double amount = 0.0;

        if (kwhUsed <= 50) {
            amount = kwhUsed * 1.50;
        } else if (kwhUsed <= 100) {
            amount = 50 * 1.50 + (kwhUsed - 50) * 2.00;
        } else if (kwhUsed <= 200) {
            amount = 50 * 1.50 + 50 * 2.00 + (kwhUsed - 100) * 2.50;
        } else {
            amount = 50 * 1.50 + 50 * 2.00 + 100 * 2.50 + (kwhUsed - 200) * 3.00;
        }

        return amount;
    }

    public static double calculateBillFlatRate(double kwhUsed, double ratePerKwh) {
        return kwhUsed * ratePerKwh;
    }
}