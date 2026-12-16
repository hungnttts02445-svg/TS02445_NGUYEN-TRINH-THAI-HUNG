package com.demo.service;

import com.demo.repository.DataStore;

public class BillingService {
    public static final int MAX_QTY = 50;
    public static final double MIN_AFTER_BULK_FOR_BHYT20 = 1_000_000;
    public static final double MAX_BHYT20_DISCOUNT = 600_000;
    public static final double MAX_VIPCARE_DISCOUNT = 1_200_000;

    @SuppressWarnings("unused")
    private final DataStore dataStore;

    public BillingService() {
        this(DataStore.getInstance());
    }

    public BillingService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public double calculateBill(double fee, int qty, String insuranceCode) {
        if (fee <= 0) {
            throw new IllegalArgumentException("Phí dịch vụ phải lớn hơn 0");
        }
        if (qty <= 0 || qty > MAX_QTY) {
            throw new IllegalArgumentException("Số lượt dịch vụ phải từ 1 đến 50");
        }

        double subtotal = fee * qty;
        double bulkDiscountRate;
        if (qty >= 6) {
            bulkDiscountRate = 0.15;
        } else if (qty >= 3) {
            bulkDiscountRate = 0.10;
        } else {
            bulkDiscountRate = 0.0;
        }

        double afterBulk = subtotal * (1.0 - bulkDiscountRate);
        double insuranceDiscount = 0.0;

        if (insuranceCode != null && !insuranceCode.trim().isEmpty()) {
            String code = insuranceCode.trim().toUpperCase();
            switch (code) {
                case "BHYT20":
                    // Seeded Bug #1: Kiểm tra ngưỡng trên subtotal thay vì afterBulk
                    if (subtotal >= MIN_AFTER_BULK_FOR_BHYT20) {
                        insuranceDiscount = Math.min(afterBulk * 0.20, MAX_BHYT20_DISCOUNT);
                    }
                    break;
                case "VIPCARE":
                    insuranceDiscount = Math.min(afterBulk * 0.30, MAX_VIPCARE_DISCOUNT);
                    break;
                default:
                    throw new IllegalArgumentException("Mã bảo hiểm / ưu đãi không hợp lệ: " + insuranceCode);
            }
        }

        return Math.round(Math.max(0.0, afterBulk - insuranceDiscount));
    }
}
